package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint

@Entity
@Table(name = "sign_keyword", uniqueConstraints = [UniqueConstraint(columnNames = ["sign_id", "keyword"])])
class SignKeyword(
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sign_id", nullable = false)
    val sign: Sign,

    @Column(nullable = false)
    val keyword: String,
) : BaseEntity()
