package com.example.ui.player

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.data.local.DemoCourseSeeder
import com.example.util.TranscriptSegment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

class MediaPlaybackController(
    context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val _currentTimeSec = MutableStateFlow(12)
    val currentTimeSec: StateFlow<Int> = _currentTimeSec.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playerError = MutableStateFlow<String?>(null)
    val playerError: StateFlow<String?> = _playerError.asStateFlow()

    private val _activeDemoSegment = MutableStateFlow(DemoCourseSeeder.demoTranscriptSegments.first())
    val activeDemoSegment: StateFlow<TranscriptSegment> = _activeDemoSegment.asStateFlow()

    private var webView: WebView? = null
    private var isPlayerReady = false
    private var pendingSeekSec: Int? = null
    private var currentVideoId: String? = null
    private var isDemoMode: Boolean = true

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingSpeakText: String? = null

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                tts?.setSpeechRate(0.95f)
                isTtsReady = true
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) { _isPlaying.value = true }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) { _isPlaying.value = false }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch(Dispatchers.Main) { _isPlaying.value = false }
                    }
                })
                pendingSpeakText?.let { text ->
                    pendingSpeakText = null
                    speakDemoText(text)
                }
            }
        }
    }

    fun setMode(isDemo: Boolean, videoId: String) {
        if (isDemoMode != isDemo || currentVideoId != videoId) {
            stopDemoSpeech()
            isDemoMode = isDemo
            currentVideoId = videoId
            _playerError.value = null
            if (isDemo) {
                val first = DemoCourseSeeder.demoTranscriptSegments.first()
                _activeDemoSegment.value = first
                _currentTimeSec.value = first.startSec
                _isPlaying.value = false
            } else {
                isPlayerReady = false
                _currentTimeSec.value = 0
                _isPlaying.value = false
            }
        }
    }

    fun attachWebView(view: WebView) {
        webView = view
    }

    fun detachWebView() {
        webView = null
        isPlayerReady = false
    }

    fun seekTo(seconds: Int, autoPlay: Boolean = true) {
        val safeSec = seconds.coerceAtLeast(0)
        _currentTimeSec.value = safeSec

        if (isDemoMode) {
            val segments = DemoCourseSeeder.demoTranscriptSegments
            val nearest = segments.minByOrNull { abs(it.startSec - safeSec) } ?: segments.first()
            _activeDemoSegment.value = nearest
            if (autoPlay) {
                speakDemoText(nearest.text)
            } else {
                stopDemoSpeech()
            }
            return
        }

        val wv = webView ?: return
        if (isPlayerReady) {
            wv.post {
                val playJs = if (autoPlay) "player.playVideo();" else ""
                wv.evaluateJavascript("if(window.player){player.seekTo($safeSec, true);$playJs}", null)
            }
        } else {
            pendingSeekSec = safeSec
        }
    }

    fun togglePlayPause() {
        if (isDemoMode) {
            if (_isPlaying.value) {
                stopDemoSpeech()
            } else {
                speakDemoText(_activeDemoSegment.value.text)
            }
            return
        }

        val wv = webView ?: return
        wv.post {
            val cmd = if (_isPlaying.value) "player.pauseVideo();" else "player.playVideo();"
            wv.evaluateJavascript("if(window.player){$cmd}", null)
        }
    }

    fun stepDemoSegment(delta: Int) {
        val segments = DemoCourseSeeder.demoTranscriptSegments
        val idx = segments.indexOf(_activeDemoSegment.value).coerceAtLeast(0)
        val nextIdx = (idx + delta).coerceIn(0, segments.lastIndex)
        val next = segments[nextIdx]
        seekTo(next.startSec, autoPlay = true)
    }

    fun requestCurrentTime(): Int {
        if (!isDemoMode) {
            webView?.post {
                webView?.evaluateJavascript(
                    "if(window.player && typeof player.getCurrentTime==='function'){AndroidBridge.onTimeUpdate(player.getCurrentTime());}",
                    null
                )
            }
        }
        return _currentTimeSec.value
    }

    private fun speakDemoText(text: String) {
        if (!isTtsReady) {
            pendingSpeakText = text
            _isPlaying.value = true
            return
        }
        val params = Bundle()
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "demo_utterance_${System.currentTimeMillis()}")
        _isPlaying.value = true
    }

    private fun stopDemoSpeech() {
        tts?.stop()
        _isPlaying.value = false
    }

    fun pauseAll() {
        if (isDemoMode) {
            stopDemoSpeech()
        } else {
            webView?.post {
                webView?.evaluateJavascript("if(window.player){player.pauseVideo();}", null)
            }
        }
    }

    fun release() {
        stopDemoSpeech()
        tts?.shutdown()
        tts = null
        detachWebView()
    }

    inner class YouTubeBridge {
        @JavascriptInterface
        fun onPlayerReady() {
            scope.launch(Dispatchers.Main) {
                isPlayerReady = true
                _playerError.value = null
                pendingSeekSec?.let { sec ->
                    pendingSeekSec = null
                    seekTo(sec, autoPlay = true)
                }
            }
        }

        @JavascriptInterface
        fun onTimeUpdate(seconds: Double) {
            scope.launch(Dispatchers.Main) {
                _currentTimeSec.value = seconds.toInt().coerceAtLeast(0)
            }
        }

        @JavascriptInterface
        fun onStateChange(state: Int) {
            scope.launch(Dispatchers.Main) {
                // YT.PlayerState.PLAYING == 1
                _isPlaying.value = (state == 1)
            }
        }

        @JavascriptInterface
        fun onError(errorCode: Int) {
            scope.launch(Dispatchers.Main) {
                _playerError.value = "YouTube embed unavailable (code $errorCode). You can still use Transcript & AI Tutor!"
            }
        }
    }
}
