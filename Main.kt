package com.example.autotap

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Path
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.provider.Settings
import android.util.Base64
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc

const val TEMPLATE_B64 = "oKGhoaGhoaGhoqKioqKioqKioqKioqOjo6Ojo6Ojo6OkpKSfn5+fn6CgoKCgoKCgoaCgoaGhoaGhoaGioaKioaKioqKio52enp6enp+fn5+fn5+fn56gn6Cgn6CgoKCgoKGhoaGhoaGhnZ2dnZ2dnZ2dnZ6dnpyfoZuenp6enp6en5+fn5+fn5+fn5+cnJycnJ2dnJydnJ2bpc3Vt5uenZ2dnZ2dnZ2enp6enp2enpqbm5ubm5ubm5ubnJi83tvVoJudnJycnJydnZ2dnZydnZ2dmZmZmZqZmZqZmpqbl8Lc2dSgmZubm5ubnJucm5ycnJycnJyYmJiYmJiYmJiYmZqWxdza0ZuZmZmampqampqampqbm5ubm5aWl5aWlpeWl5eXmJbI3NvOl5iYmJiYmZmYmZiZmZmZmpmalZWVlZWVlZaVlpaWlsvb3MqVl5eXl5eXl5eXl5eYmJiYmJiTk5STk5STlJWVlZSXzdrcxpKWlZWVlpWWlZWWlpaWlpaWl5GSkpKSkpOSj5GUkpfR2t3BkJWUlJSUlJSUlJWVlJWVlZWVkJCQkJCRkJWlmo6QmNTZ3r2MkpOSkpKSk5OTk5OTk5OTlJOPkI+QkJCOwN7Vp4ub1tnetZKYjpGQkZGRkZGSkZKSkZKSko6Ojo6Oj43F3NvVlZzY2dvJz9ari5GNkJGQkJCQkJCQkZCRjI2NjY2OiK3d1t6tnNvZ2dva3NS7z7OMi4+Pj4+Pj5CPj5CLi4uMi4yJmNjZ3b+h3NnZ2dnZ2dzc2qafkI2Ojo6Ojo6Oj4mKioqKi4qLy9zcx6jd2NnZ2dnZ2NjY192/jIyNjIyMjI2Nh4iIiIiIiYW83tzGrN3Y2dnZ2dnZ2dnZ2tqXiIuLi4uMjIyGhoaGhoaIgq/d3cCt3tjZ2dnZ2dnZ2dnZ2ZiGiomJioqKioSFhYWFhYaApNzcxLzd2NnZ2dnZ2dnZ2drWkoWIh4iIiIiIg4SEhISEhX+c3NjZ2dnZ2dnZ2dnZ2dnZ29KOhIaGhoaGhoaBgYKCgoKDf5LZ2dnZ2dnZ2dnZ2dnZ2djbzoiDhYWFhIWFhX+AgICAgIF/hs/b2NnZ2dnZ2dnZ2dnZ2N7CgIODg4OEhISEfX5+fn5+fn96tt7Y2dnZ2dnZ2dnZ2dnY36d8goGBgYKCgoJ8fHx8fXx9fXqO19rZ2dnZ2dnZ2dnZ2NzOhX6Af3+AgICAgHp7ent7e3t7fXen4NjY2dnZ2dnZ2dja3Jl5fn19fX5+fn5+eHl5eHl5eXl6enev39vY2NjY2NjY3dufd318fHx8fHx8fH13d3d3d3d3d3h5eHWf0d7e3dzd397IkHR6enp6enp7e3t7e3V1dXV2dXZ2dnZ3d3F/oLrIy8S1mHlzeHd4eHh5eHh4eXl5c3Nzc3NzdHR0dHR0dnNvcnV3dnFwdXd2dnZ1dXV2d3Z2dXZxcXFxcXFycnJyc3Jyc3R0c3NzdXV0c3R0c3p9fHZ0dXl8d29vb29wcHBwcHBxcXBxcXFycnJycnJxcnN2UCM8cHh2XVtDbG1sbW1tbW1tbm5ubm9vbm9vb3BwcHBwczcAIQAdZi4AAABra2xra2xsbGxsbGxsbGxtbW1tbW1tbHNYAGD2nwIOAXqgDw=="

class ClickService : AccessibilityService() {
    companion object { @Volatile var instance: ClickService? = null }
    override fun onServiceConnected() { instance = this }
    override fun onUnbind(intent: Intent?): Boolean { instance = null; return super.onUnbind(intent) }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50)).build()
        dispatchGesture(g, null, null)
    }
}

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        root.addView(TextView(this).apply {
            text = "1. 접근성에서 AutoTap 켜기\n2. '시작' 누르고 화면 녹화 허용\n3. 로블록스로 돌아가기"
            textSize = 16f
        })
        root.addView(Button(this).apply {
            text = "1. 접근성 설정 열기"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        root.addView(Button(this).apply {
            text = "2. 시작"
            setOnClickListener {
                if (ClickService.instance == null) {
                    Toast.makeText(this@MainActivity, "먼저 접근성에서 AutoTap을 켜주세요", Toast.LENGTH_LONG).show()
                } else {
                    val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                    startActivityForResult(mpm.createScreenCaptureIntent(), 100)
                }
            }
        })
        root.addView(Button(this).apply {
            text = "중지"
            setOnClickListener { stopService(Intent(this@MainActivity, CaptureService::class.java)) }
        })
        setContentView(root)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            startForegroundService(
                Intent(this, CaptureService::class.java).putExtra("code", resultCode).putExtra("data", data)
            )
            Toast.makeText(this, "실행 중! 로블록스로 이동하세요", Toast.LENGTH_SHORT).show()
        }
    }
}

class CaptureService : Service() {
    // 조절 가능한 값
    private val threshold = 0.65
    private val intervalMs = 200L
    private val cooldownMs = 600L
    private val procHeight = 340.0

    private var projection: MediaProjection? = null
    private var reader: ImageReader? = null
    private var display: VirtualDisplay? = null
    private var thread: HandlerThread? = null
    private var tpl: Mat? = null
    private var lastRun = 0L
    private var lastClick = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startAsForeground()
        if (intent == null || !OpenCVLoader.initLocal()) { stopSelf(); return START_NOT_STICKY }
        val code = intent.getIntExtra("code", 0)
        @Suppress("DEPRECATION")
        val data = intent.getParcelableExtra<Intent>("data") ?: run { stopSelf(); return START_NOT_STICKY }

        val bytes = Base64.decode(TEMPLATE_B64, Base64.DEFAULT)
        val t = Mat(35, 35, CvType.CV_8UC1)
        t.put(0, 0, bytes)
        tpl = t

        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        projection = mpm.getMediaProjection(code, data)
        thread = HandlerThread("capture").also { it.start() }
        val handler = Handler(thread!!.looper)
        projection!!.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { stopSelf() }
        }, handler)

        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val b = wm.currentWindowMetrics.bounds
        val w = b.width(); val h = b.height()
        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2)
        display = projection!!.createVirtualDisplay(
            "autotap", w, h, resources.displayMetrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader!!.surface, null, handler
        )
        reader!!.setOnImageAvailableListener({ r -> onFrame(r, w, h) }, handler)
        return START_NOT_STICKY
    }

    private fun onFrame(r: ImageReader, w: Int, h: Int) {
        val img = r.acquireLatestImage() ?: return
        try {
            val now = System.currentTimeMillis()
            if (now - lastRun < intervalMs || now - lastClick < cooldownMs) return
            lastRun = now
            val plane = img.planes[0]
            val rowPixels = plane.rowStride / plane.pixelStride
            val full = Bitmap.createBitmap(rowPixels, h, Bitmap.Config.ARGB_8888)
            full.copyPixelsFromBuffer(plane.buffer)
            val cropped = Bitmap.createBitmap(full, 0, 0, w, h)
            val rgba = Mat(); Utils.bitmapToMat(cropped, rgba)
            val gray = Mat(); Imgproc.cvtColor(rgba, gray, Imgproc.COLOR_RGBA2GRAY)
            val s = procHeight / h
            val small = Mat(); Imgproc.resize(gray, small, Size(), s, s, Imgproc.INTER_AREA)

            var bestVal = 0.0; var bestX = 0.0; var bestY = 0.0
            for (mul in doubleArrayOf(0.8, 0.9, 1.0, 1.1, 1.25)) {
                val t = Mat()
                Imgproc.resize(tpl!!, t, Size(), mul, mul, Imgproc.INTER_LINEAR)
                if (t.cols() >= small.cols() || t.rows() >= small.rows()) continue
                val res = Mat()
                Imgproc.matchTemplate(small, t, res, Imgproc.TM_CCOEFF_NORMED)
                val mm = Core.minMaxLoc(res)
                if (mm.maxVal > bestVal) {
                    bestVal = mm.maxVal
                    bestX = (mm.maxLoc.x + t.cols() / 2.0) / s
                    bestY = (mm.maxLoc.y + t.rows() / 2.0) / s
                }
            }
            if (bestVal >= threshold) {
                ClickService.instance?.tap(bestX.toFloat(), bestY.toFloat())
                lastClick = System.currentTimeMillis()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            img.close()
        }
    }

    private fun startAsForeground() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel("autotap", "AutoTap", NotificationManager.IMPORTANCE_LOW))
        val n: Notification = Notification.Builder(this, "autotap")
            .setContentTitle("AutoTap 실행 중")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
    }

    override fun onDestroy() {
        display?.release(); reader?.close(); projection?.stop(); thread?.quitSafely()
        super.onDestroy()
    }
}
