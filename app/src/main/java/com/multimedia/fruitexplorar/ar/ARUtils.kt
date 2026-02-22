package com.multimedia.fruitexplorar.ar

import android.content.Context
import android.graphics.BitmapFactory
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Config
import com.google.ar.core.Session

/**
 * Configures the AR Session and loads the Augmented Image Database.
 */
fun setupAugmentedImageDatabase(
    session: Session,
    config: Config,
    context: Context,
    onLog: (String) -> Unit
) {
    config.focusMode = Config.FocusMode.AUTO
    config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
    
    // Disable ARCore's light estimation to use our own custom lighting.
    config.lightEstimationMode = Config.LightEstimationMode.DISABLED

    try {
        val database = AugmentedImageDatabase(session)
        AppPages.forEach { page ->
            try {
                context.assets.open("${page.markerName}.jpg").use { inputStream ->
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    database.addImage(page.markerName, bitmap, page.physicalWidth)
                    onLog("Loaded: ${page.markerName}")
                }
            } catch (e: Exception) {
                onLog("Failed to load: ${page.markerName}")
            }
        }
        config.augmentedImageDatabase = database
    } catch (e: Exception) {
        onLog("DB Config Error: ${e.message}")
    }
}