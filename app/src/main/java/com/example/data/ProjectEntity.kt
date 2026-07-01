package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageResName: String, // e.g. "img_sample_portrait_1782896028398"
    val brightness: Float = 0f,    // -1f to 1f
    val contrast: Float = 1f,      // 0.5f to 2f
    val saturation: Float = 1f,    // 0f to 2f
    val exposure: Float = 0f,      // -1f to 1f
    val highlights: Float = 0f,    // -1f to 1f
    val shadows: Float = 0f,       // -1f to 1f
    val vignette: Float = 0f,      // 0f to 1f
    val blurRadius: Float = 0f,    // 0f to 25f (portrait depth)
    val sharpness: Float = 0f,     // 0f to 10f
    val filterName: String = "Original",
    val layersJson: String = "[]",  // List of text/sticker layers
    val isSynced: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class EditorLayer(
    val id: String,
    val type: String, // "text" or "sticker"
    val content: String, // Text content or Emoji symbol
    val colorHex: String = "#FFFFFF",
    val fontSize: Float = 24f,
    val xOffset: Float = 0f,
    val yOffset: Float = 0f,
    val scale: Float = 1f,
    val rotation: Float = 0f,
    val opacity: Float = 1f,
    val isVisible: Boolean = true
)
