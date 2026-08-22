package com.fantroller.pad.data

import androidx.compose.ui.graphics.Color

/**
 * Controller layout presets for ABXY face buttons.
 */
enum class ControllerLayout(
    val id: String,
    val displayName: String,
    val description: String,
    val topLabel: String,
    val topColor: Color,
    val bottomLabel: String,
    val bottomColor: Color,
    val leftLabel: String,
    val leftColor: Color,
    val rightLabel: String,
    val rightColor: Color
) {
    XBOX(
        id = "XBOX",
        displayName = "Xbox Style",
        description = "Standard A / B / X / Y face button layout",
        topLabel = "Y",
        topColor = Color(0xFFFFD700), // Yellow
        bottomLabel = "A",
        bottomColor = Color(0xFF00E676), // Green
        leftLabel = "X",
        leftColor = Color(0xFF29B6F6), // Blue
        rightLabel = "B",
        rightColor = Color(0xFFFF5252)  // Red
    ),
    PLAYSTATION(
        id = "PLAYSTATION",
        displayName = "PlayStation Style",
        description = "Symbolic △ / ◯ / ✕ / ☐ button layout",
        topLabel = "△",
        topColor = Color(0xFF00E676), // Green Triangle
        bottomLabel = "✕",
        bottomColor = Color(0xFF29B6F6), // Blue Cross
        leftLabel = "☐",
        leftColor = Color(0xFFFF4081), // Pink Square
        rightLabel = "◯",
        rightColor = Color(0xFFFF5252)  // Red Circle
    ),
    NINTENTO(
        id = "NINTENDO",
        displayName = "Nintendo Switch",
        description = "Inverted X/Y & A/B positions (Nintendo layout)",
        topLabel = "X",
        topColor = Color(0xFFFF5252), // Red
        bottomLabel = "B",
        bottomColor = Color(0xFFE0E0E0), // White/Silver
        leftLabel = "Y",
        leftColor = Color(0xFFE0E0E0), // White/Silver
        rightLabel = "A",
        rightColor = Color(0xFFFF5252)  // Red
    ),
    ARCADE(
        id = "ARCADE",
        displayName = "Retro Arcade",
        description = "Numeric 1 / 2 / 3 / 4 arcade button layout",
        topLabel = "4",
        topColor = Color(0xFFE040FB), // Neon Purple
        bottomLabel = "1",
        bottomColor = Color(0xFF00E5FF), // Neon Cyan
        leftLabel = "3",
        leftColor = Color(0xFFFFAB00), // Amber
        rightLabel = "2",
        rightColor = Color(0xFFFF4081)  // Pink
    );

    companion object {
        fun fromId(id: String): ControllerLayout {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: XBOX
        }
    }
}
