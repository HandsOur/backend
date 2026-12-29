package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.ZonedDateTime

@Entity
@Table(name = "recent_view", uniqueConstraints = [UniqueConstraint(columnNames = ["member_id", "sign_id"])])
class RecentView(
    @Column(name = "member_id", nullable = false)
    val memberId: Long,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sign_id", nullable = false)
    val sign: Sign,

    @Column(name = "viewed_at", nullable = false)
    val viewedAt: ZonedDateTime,
) : BaseEntity()
