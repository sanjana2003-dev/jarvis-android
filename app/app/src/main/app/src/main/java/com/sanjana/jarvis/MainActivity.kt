
package com.sanjana.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

class MainActivity : ComponentActivity(), RecognitionListener {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null

    private var status by mutableStateOf("SYSTEM ONLINE")
    private var heardText by mutableStateOf("Tap START and speak")

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) startListening()
            else status = "MICROPHONE PERMISSION DENIED"
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { result ->
            if (result == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(this)
        }

        setContent {
            JarvisScreen(
                status = status,
                heardText = heardText,
                onStart = {
                    if (checkSelfPermission(
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        startListening()
                    } else {
                        permissionLauncher.launch(
                            Manifest.permission.RECORD_AUDIO
                        )
                    }
                }
            )
        }
    }

    private fun startListening() {
        if (recognizer == null) {
            status = "VOICE RECOGNITION UNAVAILABLE"
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            Locale.US
        )
        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "Speak to Jarvis"
        )

        status = "LISTENING..."
        recognizer?.startListening(intent)
    }

    override fun onReadyForSpeech(params: Bundle?) {
        status = "I'M LISTENING"
    }

    override fun onBeginningOfSpeech() {
        status = "HEARING YOUR VOICE..."
    }

    override fun onEndOfSpeech() {
        status = "PROCESSING..."
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(
            SpeechRecognizer.RESULTS_RECOGNITION
        )

        val command = matches?.firstOrNull() ?: ""
        heardText = command

        respond(command)
    }

    private fun respond(command: String) {
        val message = when {
            command.contains("hello", true) ->
                "Hello! How can I help you?"

            command.contains("your name", true) ->
                "My name is Jarvis. Your personal assistant."

            command.contains("time", true) ->
                "The time is " +
                SimpleDateFormat("hh:mm a", Locale.US).format(Date())

            command.contains("date", true) ->
                "Today is " +
                SimpleDateFormat("EEEE, MMMM dd", Locale.US).format(Date())

            command.contains("how are you", true) ->
                "I am functioning perfectly. Thank you!"

            command.contains("thank you", true) ->
                "You're welcome!"

            else ->
                "I heard you say $command. I am still learning."
        }

        status = "JARVIS RESPONDING"
        tts?.speak(
            message,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "jarvis"
        )
    }

    override fun onError(error: Int) {
        status = "VOICE ERROR. TAP START TO TRY AGAIN."
    }

    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun JarvisScreen(
    status: String,
    heardText: String,
    onStart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B18))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "J.A.R.V.I.S",
            color = Color(0xFF00CFFF),
            fontSize = 34.sp
        )

        Spacer(Modifier.height(25.dp))

        Text(status, color = Color.White)

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = onStart,
            modifier = Modifier.size(160.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF006B9F)
            )
        ) {
            Text("START", fontSize = 22.sp)
        }

        Spacer(Modifier.height(35.dp))

        Text(
            "YOU SAID:",
            color = Color(0xFF00CFFF)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            heardText,
            color = Color.White,
            fontSize = 17.sp
        )

        Spacer(Modifier.height(35.dp))

        Text(
            "YOUR PERSONAL AI ASSISTANT",
            color = Color(0xFF00CFFF),
            fontSize = 12.sp
        )
    }
}
