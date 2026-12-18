package app.hablapana.run

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.IBinder
import android.os.PowerManager
import app.hablapana.HablaApp
import app.hablapana.MainActivity
import app.hablapana.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Vordergrunddienst für den Lauf-Modus: hält die App bei gesperrtem Bildschirm am Leben,
 * zeigt eine Benachrichtigung mit Knöpfen und nimmt Kopfhörertasten über eine MediaSession an.
 */
class RunService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var session: MediaSession
    private lateinit var audio: AudioManager
    private var focus: AudioFocusRequest? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var foreground = false

    private val controller get() = (application as HablaApp).run

    override fun onCreate() {
        super.onCreate()
        audio = getSystemService(AudioManager::class.java)
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Lauf-Modus", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Steuerung des Lauf-Modus"
            },
        )
        session = MediaSession(this, "HablaPanaRun").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = this@RunService.controller.resume()
                override fun onPause() = this@RunService.controller.pause()
                override fun onSkipToNext() = this@RunService.controller.next()
                override fun onSkipToPrevious() = this@RunService.controller.again()
                override fun onStop() = this@RunService.controller.stop()
            })
            isActive = true
        }
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "HablaPana:Run")
            .apply { acquire(3 * 60 * 60 * 1000L) }
        requestFocus()
        scope.launch {
            controller.state.collect { s ->
                if (!s.running) {
                    // Vor dem Beenden muss der Dienst einmal im Vordergrund gewesen sein
                    if (!foreground) show(s)
                    stopSelf()
                } else {
                    updateSession(s)
                    show(s)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TOGGLE -> controller.togglePause()
            ACTION_NEXT -> controller.next()
            ACTION_AGAIN -> controller.again()
            ACTION_STOP -> controller.stop()
        }
        show(controller.state.value)
        return START_NOT_STICKY
    }

    private fun requestFocus() {
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setOnAudioFocusChangeListener { change ->
                // Anruf oder andere App: anhalten. Weiter geht's per Kopfhörertaste oder Knopf.
                if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) controller.pause()
            }
            .build()
        focus = request
        audio.requestAudioFocus(request)
    }

    private fun updateSession(s: RunController.State) {
        val actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_STOP
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(if (s.paused) PlaybackState.STATE_PAUSED else PlaybackState.STATE_PLAYING, s.index.toLong(), 1f)
                .build(),
        )
    }

    private fun action(icon: Int, title: String, action: String, code: Int): Notification.Action {
        val pi = PendingIntent.getService(
            this, code, Intent(this, RunService::class.java).setAction(action),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        return Notification.Action.Builder(Icon.createWithResource(this, icon), title, pi).build()
    }

    private fun show(s: RunController.State) {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val item = s.item
        val showSolution = s.phase == RunController.Phase.SOLUTION || s.phase == RunController.Phase.REPEAT
        val notification = Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_run)
            .setContentTitle(item?.de ?: s.text?.take(80) ?: s.title.ifBlank { "Lauf-Modus" })
            .setContentText(
                when {
                    s.paused -> "Pausiert · ${(s.index + 1) * 100 / s.total.coerceAtLeast(1)} %"
                    showSolution && item != null -> item.es
                    else -> "${(s.index + 1) * 100 / s.total.coerceAtLeast(1)} % · ${s.title}"
                },
            )
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken).setShowActionsInCompactView(0, 1, 2))
            .addAction(action(android.R.drawable.ic_media_previous, "Nochmal", ACTION_AGAIN, 1))
            .addAction(
                if (s.paused) action(android.R.drawable.ic_media_play, "Weiter", ACTION_TOGGLE, 2)
                else action(android.R.drawable.ic_media_pause, "Pause", ACTION_TOGGLE, 2),
            )
            .addAction(action(android.R.drawable.ic_media_next, "Nächster", ACTION_NEXT, 3))
            .addAction(action(android.R.drawable.ic_menu_close_clear_cancel, "Beenden", ACTION_STOP, 4))
            .build()
        if (!foreground) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            foreground = true
        } else {
            getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        focus?.let { audio.abandonAudioFocusRequest(it) }
        session.isActive = false
        session.release()
        wakeLock?.let { if (it.isHeld) it.release() }
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL = "run"
        private const val NOTIFICATION_ID = 42
        private const val ACTION_TOGGLE = "app.hablapana.run.TOGGLE"
        private const val ACTION_NEXT = "app.hablapana.run.NEXT"
        private const val ACTION_AGAIN = "app.hablapana.run.AGAIN"
        private const val ACTION_STOP = "app.hablapana.run.STOP"
    }
}
