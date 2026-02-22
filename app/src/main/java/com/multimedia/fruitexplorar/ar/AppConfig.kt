package com.multimedia.fruitexplorar.ar

import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation

/**
 * Central configuration file for AR settings.
 * Adjust values here to tune model size, placement, and lighting brightness.
 */
object AppConfig {
    // ==========================================
    // 3D MODEL SETTINGS
    // ==========================================

    const val FRUIT_SCALE = 0.15f
    val FRUIT_ROTATION = Rotation(x = -90f, y = 0f, z = 0f)
    val FRUIT_POSITION = Position(x = 0.0f, y = 0.0f, z = 0.0f)
    const val MARKER_WIDTH_METERS = 0.2f

    // ==========================================
    // LIGHTING SETTINGS
    // ==========================================

    /**
     * Lighting intensities are now equalized to create a flat, shadowless look.
     * This ensures the bottom and back of the fruit are just as bright as the front.
     */
    const val LIGHT_INTENSITY_HEADLAMP = 1_000_000.0f
    const val LIGHT_INTENSITY_FILL = 1_000_000.0f    // Increased to match Headlamp
    const val LIGHT_INTENSITY_UPLIGHT = 1_000_000.0f // Increased to match Headlamp (Fixes black bottom)

    // ==========================================
    // APP BEHAVIOR SETTINGS
    // ==========================================

    const val RESET_DELAY_MS = 2000L
    const val SPEECH_RATE = 0.8f
}