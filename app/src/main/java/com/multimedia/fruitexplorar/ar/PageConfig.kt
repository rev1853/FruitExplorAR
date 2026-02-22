package com.multimedia.fruitexplorar.ar

import io.github.sceneview.math.Position

sealed class PageConfig(val markerName: String, val physicalWidth: Float = AppConfig.MARKER_WIDTH_METERS) {
    data object FrontPage : PageConfig("marker-front")
    data object ThanksPage : PageConfig("marker-thanks")
    
    class FruitPage(
        markerName: String, 
        val modelAsset: String,
        val fruitName: String, // Correct answer for voice recognition
        val description: String, 
        val scale: Float = AppConfig.FRUIT_SCALE
    ) : PageConfig(markerName)
}

val AppPages = listOf(
    PageConfig.FrontPage,
    PageConfig.ThanksPage,
    PageConfig.FruitPage(
        markerName = "marker-apple", 
        modelAsset = "Apple.glb",
        fruitName = "apple",
        description = "This is an apple. It has smooth, shiny red skin and a round shape. A small brown stem protrudes from the top where it once hung from a tree."
    ),
    PageConfig.FruitPage(
        markerName = "marker-grape", 
        modelAsset = "Grapes.glb",
        fruitName = "grape",
        description = "These are grapes. They grow in a bunch, with small, round, purple berries. The grapes are connected by a green, woody vine."
    ),
    PageConfig.FruitPage(
        markerName = "marker-lemon", 
        modelAsset = "Lemon.glb",
        fruitName = "lemon",
        description = "This is a lemon. It is an oval-shaped citrus fruit with a bright yellow, textured skin. It tapers to a small point at each end."
    ),
    PageConfig.FruitPage(
        markerName = "marker-plum", 
        modelAsset = "Plum.glb",
        fruitName = "plum",
        description = "This is a plum. It has a smooth, deep purple skin and a distinct oval shape. A shallow groove runs down one side of the fruit."
    ),
    PageConfig.FruitPage(
        markerName = "marker-avocado", 
        modelAsset = "Avocado.glb",
        fruitName = "avocado",
        description = "This is an avocado. It features a bumpy, dark-green outer skin and a unique pear-like shape. Inside, it holds a large, single seed."
    )
)