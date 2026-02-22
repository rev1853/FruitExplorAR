# Basic AR Setup Guide for Android using Sceneview

This guide documents the steps taken to create a simple Augmented Reality (AR) application that scans a 2D image marker and displays a 3D GLB model on top of it.

## Project Overview
- **App Name:** FruitExplorAr
- **Tools:** Android Studio, Kotlin, Jetpack Compose
- **Libraries:**
    - `com.google.ar:core` (ARCore)
    - `io.github.sceneview:arsceneview` (Sceneview 2.0.3)

## 1. Dependencies Setup

We added the necessary dependencies to `libs.versions.toml` and `build.gradle.kts`.

**`gradle/libs.versions.toml`**:
```toml
[versions]
# ... existing versions ...
arCore = "1.51.0"
arSceneview = "2.0.3"

[libraries]
# ... existing libraries ...
google-ar-core = { group = "com.google.ar", name = "core", version.ref = "arCore" }
ar-sceneview = { group = "io.github.sceneview", name = "arsceneview", version.ref = "arSceneview" }
```

**`app/build.gradle.kts`**:
```kotlin
dependencies {
    // ...
    implementation(libs.google.ar.core)
    implementation(libs.ar.sceneview)
    // ...
}
```

## 2. Android Manifest Configuration

We updated `AndroidManifest.xml` to request camera permissions and declare AR features.

**`app/src/main/AndroidManifest.xml`**:
- Added Permissions:
  ```xml
  <uses-permission android:name="android.permission.CAMERA" />
  <uses-feature android:name="android.hardware.camera.ar" />
  ```
- Added Application Meta-data (with `tools:replace` to handle library conflicts):
  ```xml
  <meta-data 
      android:name="com.google.ar.core" 
      android:value="required" 
      tools:replace="android:value"/>
  ```

## 3. Asset Preparation

We placed the required assets in the application's assets folder.

- **Location:** `app/src/main/assets/`
- **Files:**
    - `Marker.jpg`: The 2D image to be tracked.
    - `Apple3d.glb`: The 3D model to be displayed.

## 4. Implementation (MainActivity.kt)

We implemented the AR logic using Jetpack Compose and Sceneview.

### Key Components:

1.  **ARScreen Composable**: The main UI container.
2.  **ARScene**: The core Sceneview composable that handles the AR session and rendering.
3.  **Session Configuration**:
    - We configured the ARCore session to use an `AugmentedImageDatabase`.
    - We loaded `Marker.jpg` from assets and added it to the database.
    - We handled `ImageInsufficientQualityException` to warn if the marker image is too simple.
4.  **Model Loading**:
    - We used `modelLoader.loadModel()` to asynchronously load the `Apple3d.glb` file.
5.  **Tracking & Anchoring**:
    - In `onSessionUpdated`, we check for `AugmentedImage` trackables.
    - When the "marker" image is tracked, we create an `Anchor` at its center pose.
    - We create an `AnchorNode` attached to this anchor.
    - We create a `ModelNode` containing the loaded 3D model and add it as a child of the `AnchorNode`.
6.  **Lighting**:
    - We added a `LightNode` (Directional Light) to the scene to ensure the 3D model is visible and not black.

### Code Structure Snippet:

```kotlin
ARScene(
    // ...
    onSessionUpdated = { _, frame ->
        // 1. Detect Marker
        val graphics = frame.getUpdatedTrackables(AugmentedImage::class.java)
        for (image in graphics) {
            if (image.trackingState == TrackingState.TRACKING && image.name == "marker") {
                 // 2. Create Anchor & Nodes
                 if (anchorNode == null) {
                     val anchor = image.createAnchor(image.centerPose)
                     val newAnchorNode = AnchorNode(engine!!, anchor)
                     val modelNode = ModelNode(modelInstance = modelInstance!!, scaleToUnits = 0.1f)
                     
                     newAnchorNode.addChildNode(modelNode)
                     nodes.add(newAnchorNode)
                     anchorNode = newAnchorNode
                 }
            }
        }
    },
    onViewCreated = {
        // 3. Setup Light & Load Model
        val lightNode = LightNode(..., type = LightManager.Type.DIRECTIONAL) { ... }
        nodes.add(lightNode)
        
        scope.launch {
             val model = modelLoader.loadModel(fileLocation = "Apple3d.glb")
             modelInstance = model?.instance
        }
    }
)
```

## Troubleshooting Tips

- **Black Model**: Ensure a `LightNode` is added to the scene.
- **Insufficient Image Quality**: Use a marker image with high contrast and non-repetitive features.
- **Build Errors**: Check `libs.versions.toml` for correct Sceneview version and `AndroidManifest.xml` for the `tools:replace` attribute on the meta-data tag.
