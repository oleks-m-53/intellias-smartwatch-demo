package com.intellias.watchdemo

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CardDefaults
import androidx.wear.compose.material3.FilledTonalIconButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight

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
fun WatchDemoApp(store: AnswerStore) {
    // No answer shows the question; an answer shows the result list.
    // The initial value comes from the store, kept only when it names a known face, so missing,
    // unreadable or unknown data falls back to the question. The store is the source of truth:
    // MainActivity gives this state a new key every time the app comes back or is recreated, so it
    // is always rebuilt from the store.
    var answer by remember {
        mutableStateOf(store.load()?.key?.takeIf { key -> faces.any { it.key == key } })
    }
    val face = faces.firstOrNull { it.key == answer }

    MaterialTheme(colorScheme = brandColorScheme()) {
        // The screen stays on while the app is in the foreground, so the watch does not dim
        // in the middle of the demo; the flag goes away with the app.
        AppScaffold(modifier = Modifier.keepScreenOn()) {
            if (face == null) {
                QuestionScreen(
                    onAnswer = {
                        store.save(it)
                        answer = it
                    },
                )
            } else {
                // "Change" removes the stored answer, so the next opening also shows the question.
                ResultScreen(
                    face = face,
                    onChange = {
                        store.clear()
                        answer = null
                    },
                )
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
                text = stringResource(R.string.brand_header),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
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
private fun ResultScreen(face: Face, onChange: () -> Unit) {
    // One scrolling list: touch scrolling comes from the list, and rotary (bezel or crown)
    // scrolling is on by default because AppScaffold and ScreenScaffold share the list state.
    val listState = rememberTransformingLazyColumnState()
    val transformationSpec = rememberTransformationSpec()

    ScreenScaffold(scrollState = listState) { contentPadding ->
        TransformingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
        ) {
            item {
                // The saved answer heads the list; ListHeader keeps the first item clear of the
                // narrow top of the round screen.
                ListHeader(
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            top = ListHeaderDefaults.minimumTopListContentPadding,
                            bottom = 0.dp,
                        )
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(
                        text = stringResource(
                            R.string.saved_answer,
                            stringResource(face.emoji),
                            stringResource(face.description),
                        ),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
            item {
                // A width relative to the list keeps the longer text clear of the round edge
                // while it scrolls past the narrow top and bottom of the screen.
                Text(
                    text = stringResource(R.string.confirmation),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .transformedHeight(this, transformationSpec)
                        .graphicsLayer {
                            with(transformationSpec) { applyContentTransformation(scrollProgress) }
                        },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            item {
                Button(
                    onClick = onChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            ButtonDefaults.minimumVerticalListContentPadding,
                        )
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                    label = {
                        Text(
                            text = stringResource(R.string.change),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    },
                )
            }
            item {
                ListHeader(
                    contentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                ) {
                    Text(text = stringResource(R.string.metrics_title))
                }
            }
            item {
                MetricCard(
                    label = stringResource(R.string.metric_steps_label),
                    value = stringResource(R.string.metric_steps_value, DemoMetrics.STEPS),
                    modifier = Modifier
                        .minimumVerticalContentPadding(
                            CardDefaults.minimumVerticalListContentPadding,
                        )
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                )
            }
            item {
                MetricCard(
                    label = stringResource(R.string.metric_heart_rate_label),
                    value = stringResource(
                        R.string.metric_heart_rate_value,
                        DemoMetrics.HEART_RATE_BPM,
                    ),
                    modifier = Modifier
                        .minimumVerticalContentPadding(
                            CardDefaults.minimumVerticalListContentPadding,
                        )
                        .transformedHeight(this, transformationSpec),
                    transformation = SurfaceTransformation(transformationSpec),
                )
            }
        }
    }
}

/** A metric shown in a non-clickable card, so nothing in the metrics part looks tappable. */
@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier,
    transformation: SurfaceTransformation,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        transformation = transformation,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Text(text = value, style = MaterialTheme.typography.titleLarge)
    }
}
