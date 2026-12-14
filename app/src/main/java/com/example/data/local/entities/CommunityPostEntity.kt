package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val authorName: String,
    val authorRole: String,
    val originalLanguage: String,
    val originalContent: String,
    val translatedContent: String,
    val sentimentScore: Float, // -1.0 to 1.0
    val likesCount: Int,
    val tag: String,
    val timestamp: Long = System.currentTimeMillis()
)
