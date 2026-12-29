package com.handsour.dictionary.internal

import com.handsour.domain.BaseEntity
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.time.ZonedDateTime

@Entity
@Table(name = "sign")
class Sign(
    @Column(nullable = false)
    val name: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val description: String,

    @Column(name = "video_path", nullable = false)
    val videoPath: String,

    @Column(name = "thumbnail_path")
    val thumbnailPath: String? = null,

    @Column(name = "duration_seconds", nullable = false)
    val durationSeconds: Int,

    @Column(name = "hand_usage", nullable = false)
    val handUsage: String,

    @Column(name = "reviewed_at")
    val reviewedAt: ZonedDateTime? = null,
) : BaseEntity() {
    override fun guard() {
        require(durationSeconds >= 1) { "영상 길이는 1초 이상이어야 합니다: $durationSeconds" }
    }
}
