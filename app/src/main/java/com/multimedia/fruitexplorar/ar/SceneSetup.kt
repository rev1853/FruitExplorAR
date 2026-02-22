package com.multimedia.fruitexplorar.ar

import com.google.android.filament.LightManager
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.node.LightNode

/**
 * Configures the SceneView for a bright, shadowless, and non-interactive experience.
 */
fun setupSceneView(sceneView: ARSceneView) {
    sceneView.planeRenderer.isVisible = false
    sceneView.setOnTouchListener { _, _ -> true } // Disable all interaction
    sceneView.view.ambientOcclusionOptions.enabled = false // Disable soft shadows

    // Headlamp is attached to the camera to follow the user's view
    val headlamp = LightNode(
        engine = sceneView.engine,
        type = LightManager.Type.DIRECTIONAL
    ) {
        intensity(AppConfig.LIGHT_INTENSITY_HEADLAMP)
        direction(0.0f, 0.0f, -1.0f)
        castShadows(false)
    }
    sceneView.cameraNode.addChildNode(headlamp)

    // World-space lights are attached to the scene root to create a stable "light box"
    // that illuminates the object from all sides, regardless of camera angle.

    // 2. Fill Light (Top-Back)
    val fillLight = LightNode(
        engine = sceneView.engine,
        type = LightManager.Type.DIRECTIONAL
    ) {
        intensity(AppConfig.LIGHT_INTENSITY_FILL)
        direction(0.0f, -1.0f, 0.5f)
        castShadows(false)
    }
    sceneView.addChildNode(fillLight) // Attach to scene, not camera

    // 3. Uplight (Bottom)
    val upLight = LightNode(
        engine = sceneView.engine,
        type = LightManager.Type.DIRECTIONAL
    ) {
        intensity(AppConfig.LIGHT_INTENSITY_UPLIGHT)
        direction(0.0f, 1.0f, 0.0f)
        castShadows(false)
    }
    sceneView.addChildNode(upLight) // Attach to scene, not camera

    // 4. Left Side Light
    val leftLight = LightNode(
        engine = sceneView.engine,
        type = LightManager.Type.DIRECTIONAL
    ) {
        intensity(AppConfig.LIGHT_INTENSITY_FILL)
        direction(-1.0f, 0.0f, 0.0f)
        castShadows(false)
    }
    sceneView.addChildNode(leftLight) // Attach to scene, not camera

    // 5. Right Side Light
    val rightLight = LightNode(
        engine = sceneView.engine,
        type = LightManager.Type.DIRECTIONAL
    ) {
        intensity(AppConfig.LIGHT_INTENSITY_FILL)
        direction(1.0f, 0.0f, 0.0f)
        castShadows(false)
    }
    sceneView.addChildNode(rightLight) // Attach to scene, not camera
}