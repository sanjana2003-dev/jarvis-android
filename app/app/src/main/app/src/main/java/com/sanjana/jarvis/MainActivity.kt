
package com.sanjana.jarvis

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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

class MainActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }

        setContent {
            JarvisScreen { message ->
                tts?.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "jarvis"
                )
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun JarvisScreen(onSpeak: (String) -> Unit) {

    var status by remember { mutableStateOf("SYSTEM ONLINE") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050B18)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "J.A.R.V.I.S",
            color = Color(0xFF00CFFF),
            fontSize = 34.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = status,
            color = Color.White,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                status = "HELLO! I AM JARVIS"
                onSpeak("Hello! I am Jarvis. How can I help you?")
            },
            modifier = Modifier.size(160.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF006B9F)
            )
        ) {
            Text("START", color = Color.White, fontSize = 22.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "YOUR PERSONAL AI ASSISTANT",
            color = Color(0xFF00CFFF),
            fontSize = 12.sp
        )
    }
}
