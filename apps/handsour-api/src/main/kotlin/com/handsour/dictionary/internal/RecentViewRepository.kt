package com.handsour.dictionary.internal

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.transaction.annotation.Transactional
import java.time.ZonedDateTime

interface RecentViewRepository : JpaRepository<RecentView, Long> {
    /** 처음 본 표현이면 줄을 만들고, 이미 본 표현이면 본 시각만 바꾼다. */
    @Transactional
    @Modifying
    @Query(
        value = """
            INSERT INTO recent_view (member_id, sign_id, viewed_at, created_at, updated_at)
            VALUES (:memberId, :signId, :viewedAt, :viewedAt, :viewedAt)
            ON DUPLICATE KEY UPDATE viewed_at = :viewedAt, updated_at = :viewedAt
        """,
        nativeQuery = true,
    )
    fun record(memberId: Long, signId: Long, viewedAt: ZonedDateTime)
}
