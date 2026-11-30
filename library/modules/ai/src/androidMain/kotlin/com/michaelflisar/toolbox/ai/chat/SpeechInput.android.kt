package com.michaelflisar.toolbox.ai.chat

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
internal fun rememberAndroidSpeechInputController(
    prompt: String,
    onResult: (String) -> Unit,
    onUnavailable: () -> Unit,
): SpeechInputController {
    val context = LocalContext.current
    val currentOnResult = rememberUpdatedState(onResult)
    val currentOnUnavailable = rememberUpdatedState(onUnavailable)
    val intent = remember(prompt) {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            .putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
    val speechAvailable = remember(context, intent) {
        context.packageManager
            .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .isNotEmpty()
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.takeIf(String::isNotBlank)
                ?.let { currentOnResult.value(it) }
        }
    }

    return remember(launcher, intent, speechAvailable) {
        object : SpeechInputController {
            override val isAvailable = speechAvailable

            override fun start() {
                if (!speechAvailable) {
                    currentOnUnavailable.value()
                    return
                }
                try {
                    launcher.launch(intent)
                } catch (_: ActivityNotFoundException) {
                    currentOnUnavailable.value()
                }
            }
        }
    }
}
