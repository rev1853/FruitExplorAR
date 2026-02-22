package com.multimedia.fruitexplorar

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.ar.core.AugmentedImage
import com.google.ar.core.TrackingState
import com.multimedia.fruitexplorar.ar.*
import com.multimedia.fruitexplorar.ui.theme.FruitExplorARTheme
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FruitExplorARTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ARScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ARScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activePage by remember { mutableStateOf<PageConfig?>(null) }
    var quizState by remember { mutableStateOf(QuizState.ASKING) }
    var quizResult by remember { mutableStateOf<Boolean?>(null) }
    var isResetting by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var showRefreshButton by remember { mutableStateOf(false) }

    // --- Voice Recognition ---
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
    }

    val recognitionListener = object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val spokenText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.get(0) ?: ""
            val fruitPage = activePage as? PageConfig.FruitPage
            quizResult = fruitPage?.fruitName?.equals(spokenText, ignoreCase = true) == true
            quizState = QuizState.SHOWING_RESULT
            scope.launch {
                delay(2000)
                quizState = QuizState.REVEALED
            }
        }
        override fun onError(error: Int) { quizState = QuizState.ASKING }
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
        override fun onPartialResults(partialResults: Bundle?) {}
    }
    speechRecognizer.setRecognitionListener(recognitionListener)

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            quizState = QuizState.LISTENING
            speechRecognizer.startListening(speechIntent)
        }
    }

    // --- TTS Engine ---
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val ttsListener = object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { isSpeaking = true }
            override fun onDone(utteranceId: String?) { isSpeaking = false }
            override fun onError(utteranceId: String?) { isSpeaking = false }
        }
        val textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.apply {
                    language = Locale.US
                    setSpeechRate(AppConfig.SPEECH_RATE)
                    setOnUtteranceProgressListener(ttsListener)
                }
            }
        }
        tts = textToSpeech
        onDispose { tts?.shutdown() }
    }
    
    val activeNodes = remember { mutableMapOf<String, AnchorNode>() }
    var arSceneView by remember { mutableStateOf<ARSceneView?>(null) }

    // --- Refresh Button Timer ---
    LaunchedEffect(activePage, isResetting) {
        if (activePage == null && !isResetting) {
            delay(5000)
            if (activePage == null) {
                showRefreshButton = true
            }
        } else {
            showRefreshButton = false
        }
    }

    fun onViewCreated(sceneView: ARSceneView) {
        arSceneView = sceneView
        setupSceneView(sceneView)
    }

    // --- Stable Manual Reset Logic ---
    fun resetAR() {
        if (isResetting) return
        isResetting = true
        activePage = null
        quizState = QuizState.ASKING
        quizResult = null
        showRefreshButton = false
        tts?.stop()
        isSpeaking = false

        Log.i("AR_LIFECYCLE", "RESET: Pausing session and cleaning scene.")
        scope.launch {
            arSceneView?.session?.pause()
            activeNodes.values.forEach { it.destroy() }
            activeNodes.clear()
            delay(100)
            arSceneView?.session?.resume()
            Log.i("AR_LIFECYCLE", "SESSION RESUMED.")
            delay(AppConfig.RESET_DELAY_MS)
            isResetting = false
            Log.i("AR_LIFECYCLE", "SCANNING ENABLED.")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        ARScene(
            modifier = Modifier.fillMaxSize(),
            onSessionUpdated = { session, _ -> 
                if (activePage == null && !isResetting) {
                    // Use session.getAllTrackables to ensure reliable detection
                    val trackables = session.getAllTrackables(AugmentedImage::class.java)
                    for (image in trackables) {
                        if (image.trackingState == TrackingState.TRACKING &&
                            image.trackingMethod == AugmentedImage.TrackingMethod.FULL_TRACKING) {

                            val page = AppPages.find { it.markerName == image.name }
                            if (page != null) {
                                Log.i("AR_LIFECYCLE", "SUCCESSFUL DETECTION of '${page.markerName}'. Locking state.")
                                activePage = page

                                if (page is PageConfig.FruitPage) {
                                    val view = arSceneView
                                    val engine = arSceneView?.engine
                                    val modelLoader = arSceneView?.modelLoader
                                    if (view != null && engine != null && modelLoader != null) {
                                        handleModelCreation(page, image, engine, modelLoader, scope, activeNodes, view) { Log.i("AR_LIFECYCLE", it) }
                                    }
                                }
                                break
                            }
                        }
                    }
                }
            },
            sessionConfiguration = { session, config -> setupAugmentedImageDatabase(session, config, context) {} },
            onViewCreated = ::onViewCreated
        )

        // --- UI Layer ---
        if (activePage != null && !isResetting) {
            when (val page = activePage) {
                is PageConfig.FrontPage -> FrontPageUI()
                is PageConfig.ThanksPage -> ThanksPageUI { text ->
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "thanks")
                }
                is PageConfig.FruitPage -> {
                    when (quizState) {
                        QuizState.ASKING -> QuizContent(quizState) { requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                        QuizState.LISTENING -> QuizContent(quizState) { speechRecognizer.stopListening() }
                        QuizState.SHOWING_RESULT -> quizResult?.let { ResultDialog(it) }
                        QuizState.REVEALED -> FruitPageContent(isSpeaking) {
                            if (isSpeaking) {
                                tts?.stop()
                                isSpeaking = false
                            } else {
                                // Corrected spelling to use commas, not hyphens.
                                val spelling = page.fruitName.uppercase().map { it }.joinToString(", ")
                                val fullText = "This is a ${page.fruitName}. $spelling. ${page.fruitName}. ${page.description}"
                                tts?.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, page.markerName)
                            }
                        }
                    }
                }
                else -> {}
            }

            Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopEnd) {
                IconButton(onClick = { resetAR() }, colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF7C902C))) {
                    Icon(Icons.Default.Close, "Close", tint = Color.White, modifier = Modifier.padding(4.dp))
                }
            }
        }

        if (showRefreshButton) {
            RefreshButton { resetAR() }
        }
    }
}