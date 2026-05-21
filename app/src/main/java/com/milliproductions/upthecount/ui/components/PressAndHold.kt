package com.milliproductions.upthecount.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.composed
import kotlinx.coroutines.coroutineScope

fun Modifier.repeatWhilePressed(
    initialDelay: Long = 300L,
    interval: Long = 80L,
    onRepeat: () -> Unit
): Modifier = composed {
    pointerInput(Unit) {
        coroutineScope {
            while (true) {
                awaitPointerEventScope {
                    awaitFirstDown(requireUnconsumed = false)

                    var pressed = true

                    val job = launch {
                        delay(initialDelay)
                        while (pressed) {
                            onRepeat()
                            delay(interval)
                        }
                    }

                    waitForUpOrCancellation()
                    pressed = false
                    job.cancel()
                }
            }
        }
    }
}