package com.spatialdeck.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Mode { FOCUS, BREAK }
enum class AiStatus { IDLE, LOADING, DONE, ERROR }

private const val FOCUS_MS = 25 * 60 * 1000L
private const val BREAK_MS = 5 * 60 * 1000L

const val SAMPLE_SNIPPET = """function average(nums) {
  let total = 0;
  for (let i = 0; i <= nums.length; i++) {
    total += nums[i];
  }
  return total / nums.length;
}"""

class DeckController {

    // ── Pomodoro ────────────────────────────────────────────────────────────
    var mode by mutableStateOf(Mode.FOCUS)
        private set
    var running by mutableStateOf(false)
        private set
    var remainingMs by mutableLongStateOf(FOCUS_MS)
        private set
    var completed by mutableIntStateOf(0)
        private set

    private var endsAt = 0L

    fun durationMs(): Long = if (mode == Mode.FOCUS) FOCUS_MS else BREAK_MS

    fun left(): Long =
        if (running) (endsAt - System.currentTimeMillis()).coerceAtLeast(0L) else remainingMs

    fun toggle() {
        if (running) pause() else start()
    }

    fun start() {
        endsAt = System.currentTimeMillis() + remainingMs
        running = true
    }

    fun pause() {
        remainingMs = left()
        running = false
    }

    fun reset() {
        running = false
        remainingMs = durationMs()
    }

    fun setMode(next: Mode) {
        mode = next
        reset()
    }

    /**
     * Wall-clock based tick loop. It is driven by LaunchedEffect in DeckStage,
     * so it stays accurate even if a frame is dropped.
     */
    suspend fun runClock() {
        while (true) {
            delay(200)
            if (running) {
                remainingMs = left()
                if (remainingMs <= 0L) {
                    val wasFocus = mode == Mode.FOCUS
                    if (wasFocus) completed++
                    setMode(if (wasFocus) Mode.BREAK else Mode.FOCUS)
                }
            }
        }
    }

    // ── AI ──────────────────────────────────────────────────────────────────
    var apiKey by mutableStateOf("")
    var baseUrl by mutableStateOf("https://api.openai.com/v1")
    var model by mutableStateOf("gpt-6-luna")
    var snippet by mutableStateOf("")

    var aiStatus by mutableStateOf(AiStatus.IDLE)
        private set
    var aiKind by mutableStateOf("review")
        private set
    var aiText by mutableStateOf("")
        private set
    var aiError by mutableStateOf("")
        private set
    var notice by mutableStateOf("")
        private set

    private var aiJob: Job? = null

    fun setNotice(message: String) {
        notice = message
    }

    fun runAi(kind: String, scope: CoroutineScope) {
        if (aiStatus == AiStatus.LOADING) return

        val text = snippet.trim()
        val key = apiKey.trim()
        val base = baseUrl.trim().trimEnd('/')
        val name = model.trim()

        val problem = when {
            text.isEmpty() -> "Add code or text first."
            !base.startsWith("http://") && !base.startsWith("https://") ->
                "Endpoint must start with http:// or https://"
            name.isEmpty() -> "Enter a model name."
            key.isEmpty() && base.contains("api.openai.com", ignoreCase = true) ->
                "Add an API key first."
            else -> ""
        }
        if (problem.isNotEmpty()) {
            notice = problem
            return
        }

        aiKind = kind
        aiStatus = AiStatus.LOADING
        aiText = ""
        aiError = ""
        notice = ""

        aiJob = scope.launch {
            try {
                aiText = AiClient(key, base, name).complete(kind, text)
                aiStatus = AiStatus.DONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                aiError = e.message ?: "Request failed."
                aiStatus = AiStatus.ERROR
            }
        }
    }

    fun stopAi() {
        aiJob?.cancel()
        aiJob = null
        if (aiStatus == AiStatus.LOADING) {
            aiStatus = if (aiText.isBlank()) AiStatus.IDLE else AiStatus.DONE
        }
    }

    fun clearAi() {
        aiStatus = AiStatus.IDLE
        aiText = ""
        aiError = ""
        aiKind = "review"
        notice = ""
    }
}
