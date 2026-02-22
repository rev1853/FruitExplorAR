package com.multimedia.fruitexplorar.ar

import android.util.Log
import com.google.android.filament.Engine
import com.google.android.filament.utils.Float3
import com.google.ar.core.AugmentedImage
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Handles the creation and loading of 3D models for Augmented Images.
 */
fun handleModelCreation(
    page: PageConfig.FruitPage,
    image: AugmentedImage,
    engine: Engine,
    modelLoader: ModelLoader,
    scope: CoroutineScope,
    activeNodes: MutableMap<String, AnchorNode>,
    sceneView: ARSceneView,
    onLog: (String) -> Unit
) {
    if (activeNodes.containsKey(page.markerName)) return

    val logMsg = "Attempting to Render Object: '${page.modelAsset}' for Marker: '${page.markerName}'"
    onLog(logMsg)
    Log.i("AR_DIAGNOSE", logMsg)
    
    val anchor = image.createAnchor(image.centerPose)
    val anchorNode = AnchorNode(engine, anchor)

    scope.launch {
        try {
            val modelInstance = modelLoader.createModelInstance(
                assetFileLocation = page.modelAsset
            )

            if (modelInstance != null) {

                val modelNode = ModelNode(
                    modelInstance = modelInstance,
                    scaleToUnits = page.scale
                ).apply {
                    isShadowReceiver = false
                    isShadowCaster = false
                    // Fix orientation: Rotate -90 on X axis to stand model upright
                    rotation = AppConfig.FRUIT_ROTATION
                    
                    // Apply Global Config Position
                    position = AppConfig.FRUIT_POSITION

                    // DISABLE INTERACTION to prevent "Ghost Object" bugs.
                    isPositionEditable = false
                    isRotationEditable = false
                    isScaleEditable = false
                }
                
                Log.i("AR_DIAGNOSE", "SUCCESS: Rendered '${page.modelAsset}' at Scale: ${page.scale}")
                onLog("Model Placed. Scale: ${page.scale}")
                
                anchorNode.addChildNode(modelNode)
            } else {
                val err = "FAILURE: Could not load '${page.modelAsset}' (Instance is null)"
                Log.e("AR_DIAGNOSE", err)
                onLog(err)
            }
        } catch (e: Exception) {
            val err = "EXCEPTION: Error loading '${page.modelAsset}': ${e.message}"
            Log.e("AR_DIAGNOSE", err)
            onLog(err)
        }
    }

    sceneView.addChildNode(anchorNode)
    activeNodes[page.markerName] = anchorNode
}