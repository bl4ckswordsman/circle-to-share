package eu.woshicado.circletoshare.capture

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager

/**
 * Opens the crop tool for other apps: automation apps (Tasker's and
 * MacroDroid's "Send Intent" to an activity, action [ACTION]) and the
 * shortcuts: the app shortcut on the launcher icon, and the one made through
 * CaptureShortcutActivity. [CaptureReceiver] answers the same [ACTION] as a
 * broadcast without starting an activity. Exported, as ScreenshotTile's
 * trigger is: whoever starts it only gets the tool shown to the person at the
 * phone, never the picture.
 *
 * Uses a transparent, non-focusable window and waits to finish until the
 * screenshot has been taken so launchers that return to Home on task exit
 * (such as Good Lock on One UI 9) don't switch away before the capture runs.
 */
class CaptureTriggerActivity : CaptureStarterActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val safetyFinish = Runnable { finishQuietly() }

    override val finishAfterCapture: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        window.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        )
        super.onCreate(savedInstanceState)
        if (!isFinishing) {
            handler.postDelayed(safetyFinish, SAFETY_TIMEOUT_MS)
        }
    }

    override fun request(service: ScreenshotAccessibilityService) =
        service.triggerCaptureFromApp(onCaptureFinished = { finishQuietly() })

    override fun onDestroy() {
        handler.removeCallbacks(safetyFinish)
        super.onDestroy()
    }

    private fun finishQuietly() {
        handler.removeCallbacks(safetyFinish)
        if (!isFinishing && !isDestroyed) {
            finish()
        }
    }

    companion object {
        private const val SAFETY_TIMEOUT_MS = 2000L

        /** The action other apps start it with. */
        const val ACTION = "eu.woshicado.circletoshare.CAPTURE"

        /** What starts it, for a shortcut (see CaptureShortcutActivity, and
         *  res/xml/shortcuts.xml for the app shortcut). */
        fun intent(context: Context): Intent = Intent(ACTION).setClass(context, CaptureTriggerActivity::class.java)
    }
}
