package com.handsour.dictionary.internal

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import java.time.ZonedDateTime

interface RecentSearchRepository : JpaRepository<RecentSearch, Long> {
    /** 앞뒤 빈칸을 지우고 저장한다. 남는 글자가 없거나 최대 길이를 넘으면 저장하지 않는다. */
    @Transactional
    fun record(memberId: Long, keyword: String, searchedAt: ZonedDateTime) {
        val trimmed = keyword.trim()
        val length = trimmed.codePointCount(0, trimmed.length)
        if (length in 1..RecentSearch.MAX_KEYWORD_LENGTH) {
            upsert(memberId, trimmed, searchedAt)
        }
    }

    /** 처음 찾은 말이면 줄을 만들고, 이미 찾은 말이면 찾은 시각만 바꾼다. */
    @Transactional
    @Modifying
    @Query(
        value = """
            INSERT INTO recent_search (member_id, keyword, searched_at, created_at, updated_at)
            VALUES (:memberId, :keyword, :searchedAt, :searchedAt, :searchedAt)
            ON DUPLICATE KEY UPDATE searched_at = :searchedAt, updated_at = :searchedAt
        """,
        nativeQuery = true,
    )
    fun upsert(memberId: Long, keyword: String, searchedAt: ZonedDateTime)
}
