package com.intellias.watchdemo

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text

/** One answer option: the emoji face shown on the button and its spoken description. */
private data class Face(
    val key: String,
    @StringRes val emoji: Int,
    @StringRes val description: Int,
)

private val faces = listOf(
    Face(key = "good", emoji = R.string.face_good, description = R.string.face_good_description),
    Face(key = "okay", emoji = R.string.face_okay, description = R.string.face_okay_description),
    Face(key = "bad", emoji = R.string.face_bad, description = R.string.face_bad_description),
)

@Composable
fun WatchDemoApp() {
    // No answer shows the question; a tapped answer shows the confirmation.
    // rememberSaveable keeps the answer when the activity is recreated.
    var answer by rememberSaveable { mutableStateOf<String?>(null) }

    MaterialTheme {
        AppScaffold {
            if (answer == null) {
                QuestionScreen(onAnswer = { answer = it })
            } else {
                ConfirmationScreen()
            }
        }
    }
}

@Composable
fun QuestionScreen(onAnswer: (String) -> Unit) {
    ScreenScaffold { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.question),
                modifier = Modifier.fillMaxWidth(0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                faces.forEach { face ->
                    val description = stringResource(face.description)
                    // Wear M3 icon buttons are 52 dp by default and enforce the 48 dp minimum
                    // touch target through minimumInteractiveComponentSize internally.
                    FilledTonalIconButton(
                        onClick = { onAnswer(face.key) },
                        modifier = Modifier.semantics { contentDescription = description },
                    ) {
                        Text(text = stringResource(face.emoji), fontSize = 26.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmationScreen() {
    ScreenScaffold { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.confirmation),
                modifier = Modifier.fillMaxWidth(0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
