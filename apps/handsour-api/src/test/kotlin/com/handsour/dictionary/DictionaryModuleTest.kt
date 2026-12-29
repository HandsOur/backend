package com.handsour.dictionary

import com.handsour.dictionary.internal.Category
import com.handsour.dictionary.internal.CategoryRepository
import com.handsour.dictionary.internal.Favorite
import com.handsour.dictionary.internal.FavoriteRepository
import com.handsour.dictionary.internal.RecentSearchRepository
import com.handsour.dictionary.internal.RecentViewRepository
import com.handsour.dictionary.internal.Sign
import com.handsour.dictionary.internal.SignCategory
import com.handsour.dictionary.internal.SignCategoryRepository
import com.handsour.dictionary.internal.SignKeyword
import com.handsour.dictionary.internal.SignKeywordRepository
import com.handsour.dictionary.internal.SignRelation
import com.handsour.dictionary.internal.SignRelationRepository
import com.handsour.dictionary.internal.SignRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.InvalidDataAccessApiUsageException
import org.springframework.modulith.test.ApplicationModuleTest
import java.time.ZoneId
import java.time.ZonedDateTime

@ApplicationModuleTest(extraIncludes = ["testcontainers"])
class DictionaryModuleTest(
    @Autowired private val categoryRepository: CategoryRepository,
    @Autowired private val signRepository: SignRepository,
    @Autowired private val signCategoryRepository: SignCategoryRepository,
    @Autowired private val signKeywordRepository: SignKeywordRepository,
    @Autowired private val signRelationRepository: SignRelationRepository,
    @Autowired private val favoriteRepository: FavoriteRepository,
    @Autowired private val recentViewRepository: RecentViewRepository,
    @Autowired private val recentSearchRepository: RecentSearchRepository,
) {
    private val seoul = ZoneId.of("Asia/Seoul")
    private val monday = ZonedDateTime.of(2026, 12, 28, 9, 0, 0, 0, seoul)
    private val tuesday = monday.plusDays(1)

    @Test
    fun `표현 하나를 카테고리 두 개에 넣고 카테고리마다 순서를 다르게 바꾼다`() {
        val greeting = saveCategory("인사")
        val emotion = saveCategory("감정")
        val hello = saveSign("안녕하세요")
        val fine = saveSign("괜찮아요")
        signCategoryRepository.save(SignCategory(hello, greeting, 1))
        val fineInGreeting = signCategoryRepository.save(SignCategory(fine, greeting, 2))
        val fineInEmotion = signCategoryRepository.save(SignCategory(fine, emotion, 1))

        signCategoryRepository.save(fineInGreeting.apply { displayOrder = 7 })
        signCategoryRepository.save(fineInEmotion.apply { displayOrder = 3 })

        val orders = signCategoryRepository.findAll()
            .filter { it.sign.id == fine.id }
            .associate { it.category.id to it.displayOrder }
        assertEquals(mapOf(greeting.id to 7, emotion.id to 3), orders)
    }

    @Test
    fun `표현을 카테고리에서 뺐다가 다시 넣는다`() {
        val category = saveCategory("가족")
        val sign = saveSign("엄마")
        val link = signCategoryRepository.save(SignCategory(sign, category, 1))
        assertThrows<DataIntegrityViolationException> { signCategoryRepository.save(SignCategory(sign, category, 2)) }

        signCategoryRepository.delete(link)
        assertTrue(signCategoryRepository.findAll().none { it.sign.id == sign.id })

        signCategoryRepository.save(SignCategory(sign, category, 5))
        assertEquals(listOf(5), signCategoryRepository.findAll().filter { it.sign.id == sign.id }.map { it.displayOrder })
    }

    @Test
    fun `같은 회원이 같은 표현을 두 번 즐겨찾기할 수 없고 껐다가 다시 켤 수 있다`() {
        val sign = saveSign("고마워요")
        val favorite = favoriteRepository.save(Favorite(MEMBER, sign))
        favoriteRepository.save(Favorite(OTHER_MEMBER, sign))
        assertThrows<DataIntegrityViolationException> { favoriteRepository.save(Favorite(MEMBER, sign)) }

        favoriteRepository.delete(favorite)
        assertEquals(listOf(OTHER_MEMBER), favoriteRepository.findAll().filter { it.sign.id == sign.id }.map { it.memberId })

        favoriteRepository.save(Favorite(MEMBER, sign))
        val members = favoriteRepository.findAll().filter { it.sign.id == sign.id }.map { it.memberId }
        assertEquals(listOf(MEMBER, OTHER_MEMBER), members.sorted())
    }

    @Test
    fun `같은 표현을 다시 보면 줄이 늘지 않고 본 시각만 바뀐다`() {
        val sign = saveSign("사랑해요")
        recentViewRepository.record(MEMBER, sign.id, monday)
        val first = recentViewRepository.findAll().single { it.sign.id == sign.id }
        assertTrue(first.viewedAt.isEqual(monday))
        assertTrue(first.createdAt.isEqual(monday))

        recentViewRepository.record(MEMBER, sign.id, tuesday)

        val again = recentViewRepository.findAll().single { it.sign.id == sign.id }
        assertEquals(first.id, again.id)
        assertTrue(again.viewedAt.isEqual(tuesday))
        assertTrue(again.createdAt.isEqual(monday))
    }

    @Test
    fun `같은 말을 다시 찾으면 줄이 늘지 않고 찾은 시각만 바뀐다`() {
        val member = 101L
        recentSearchRepository.record(member, "안녕", monday)
        recentSearchRepository.record(member, "감사", monday)
        val first = searchesOf(member).single { it.keyword == "안녕" }

        recentSearchRepository.record(member, "  안녕 ", tuesday)

        assertEquals(setOf("안녕", "감사"), searchesOf(member).map { it.keyword }.toSet())
        assertEquals(2, searchesOf(member).size)
        val again = searchesOf(member).single { it.keyword == "안녕" }
        assertEquals(first.id, again.id)
        assertTrue(again.searchedAt.isEqual(tuesday))
        assertTrue(again.createdAt.isEqual(monday))
    }

    @Test
    fun `검색어는 50자까지 저장하고 빈 말과 50자를 넘는 말은 저장하지 않는다`() {
        val member = 102L
        val longest = "👋".repeat(50)

        recentSearchRepository.record(member, "   ", monday)
        recentSearchRepository.record(member, "가".repeat(51), monday)
        recentSearchRepository.record(member, longest, monday)

        assertEquals(listOf(longest), searchesOf(member).map { it.keyword })
    }

    @Test
    fun `즐겨찾기가 있는 표현도 지운 표시를 남긴다`() {
        val sign = saveSign("미안해요")
        favoriteRepository.save(Favorite(MEMBER, sign))

        signRepository.save(sign.apply { delete() })

        assertNotNull(signRepository.findById(sign.id).orElseThrow().deletedAt)
        assertEquals(1, favoriteRepository.findAll().count { it.sign.id == sign.id })
    }

    @Test
    fun `300자 설명이 잘리지 않고 저장된다`() {
        val description = "가나다라마바사아자차".repeat(30)

        val id = saveSign("긴 설명", description = description).id

        assertEquals(300, description.length)
        assertEquals(description, signRepository.findById(id).orElseThrow().description)
    }

    @Test
    fun `영상 길이가 1초보다 짧은 표현은 저장할 수 없다`() {
        assertThrows<InvalidDataAccessApiUsageException> { saveSign("짧은 영상", durationSeconds = 0) }
        assertEquals(1, saveSign("1초 영상", durationSeconds = 1).durationSeconds)
    }

    @Test
    fun `카테고리 이름과 표현의 검색어는 중복될 수 없고 다른 표현은 같은 검색어를 쓸 수 있다`() {
        saveCategory("숫자")
        assertThrows<DataIntegrityViolationException> { saveCategory("숫자") }

        val hello = saveSign("안녕")
        val nice = saveSign("반가워요")
        signKeywordRepository.save(SignKeyword(hello, "반갑습니다"))
        signKeywordRepository.save(SignKeyword(nice, "반갑습니다"))
        assertThrows<DataIntegrityViolationException> { signKeywordRepository.save(SignKeyword(hello, "반갑습니다")) }
    }

    @Test
    fun `관련 표현은 한 방향으로 한 번만 잇고 자기 자신은 이을 수 없다`() {
        val hello = saveSign("안녕하세요")
        val goodbye = saveSign("안녕히 가세요")
        signRelationRepository.save(SignRelation(hello, goodbye))
        signRelationRepository.save(SignRelation(goodbye, hello))

        assertThrows<DataIntegrityViolationException> { signRelationRepository.save(SignRelation(hello, goodbye)) }
        assertThrows<InvalidDataAccessApiUsageException> { signRelationRepository.save(SignRelation(hello, hello)) }
    }

    private fun saveCategory(name: String) = categoryRepository.save(Category(name, iconKey = "icon", displayOrder = 1))

    private fun saveSign(name: String, description: String = "설명", durationSeconds: Int = 4) = signRepository.save(
        Sign(
            name = name,
            description = description,
            videoPath = "signs/video.mp4",
            durationSeconds = durationSeconds,
            handUsage = "오른손 (한 손)",
        ),
    )

    private fun searchesOf(memberId: Long) = recentSearchRepository.findAll().filter { it.memberId == memberId }

    companion object {
        private const val MEMBER = 1L
        private const val OTHER_MEMBER = 2L
    }
}
