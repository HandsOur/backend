package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "sign_relation", uniqueConstraints = [UniqueConstraint(columnNames = ["sign_id", "related_sign_id"])])
class SignRelation(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sign_id", nullable = false)
    val sign: Sign,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "related_sign_id", nullable = false)
    val relatedSign: Sign,
) : BaseEntity() {
    override fun guard() {
        require(sign.id != relatedSign.id) { "자기 자신을 관련 표현으로 이을 수 없습니다: ${sign.id}" }
    }
}
