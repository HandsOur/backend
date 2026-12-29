package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.ZonedDateTime

@Entity
@Table(name = "recent_search", uniqueConstraints = [UniqueConstraint(columnNames = ["member_id", "keyword"])])
class RecentSearch(
    @Column(name = "member_id", nullable = false)
    val memberId: Long,

    @Column(nullable = false, length = MAX_KEYWORD_LENGTH)
    val keyword: String,

    @Column(name = "searched_at", nullable = false)
    val searchedAt: ZonedDateTime,
) : BaseEntity() {
    companion object {
        const val MAX_KEYWORD_LENGTH = 50
    }
}
