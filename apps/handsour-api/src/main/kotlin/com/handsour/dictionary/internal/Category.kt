package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "category")
class Category(
    @Column(nullable = false, unique = true)
    val name: String,

    @Column(name = "icon_key", nullable = false)
    val iconKey: String,

    @Column(name = "display_order", nullable = false)
    val displayOrder: Int,
) : BaseEntity()
