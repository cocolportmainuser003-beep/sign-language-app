package com.ks903.jsl

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.ks903.jsl.databinding.ActivityMainBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var cameraExecutor: ExecutorService
    private var handEngine: HandLandmarkerEngine? = null

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else binding.statusText.text = "カメラ権限が必要です。設定から許可してください。"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.directionGroup.check(R.id.signToTextButton)
        binding.directionGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when (checkedId) {
                R.id.signToTextButton -> {
                    binding.resultText.text = "カメラで日本手話の動作特徴を取得します。"
                    binding.japaneseInput.isEnabled = false
                }
                R.id.textToSignButton -> {
                    binding.resultText.text = "日本語を入力し、端末内のJSL辞書から表示します。"
                    binding.japaneseInput.isEnabled = true
                }
            }
        }
        binding.japaneseInput.isEnabled = false
        binding.playSignButton.isEnabled = false
        binding.playSignButton.setOnClickListener {
            binding.resultText.text = "JSL辞書データは次の実装段階で追加します。"
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) startCamera()
        else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.cameraPreview.surfaceProvider)
            }
            val selector = CameraSelector.DEFAULT_FRONT_CAMERA

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            val modelAvailable = try {
                assets.open("models/hand_landmarker.task").use { true }
            } catch (_: Exception) {
                false
            }

            if (modelAvailable && handEngine == null) {
                try {
                    handEngine = HandLandmarkerEngine(
                        context = this,
                        onHandsDetected = { hands, points ->
                            runOnUiThread {
                                if (!isFinishing) {
                                    binding.statusText.text = "端末内推論：検出した手 $hands / 2"
                                    binding.resultText.text =
                                        "ランドマーク $points 点を取得。これは手の位置情報であり、JSL翻訳結果ではありません。"
                                }
                            }
                        },
                        onError = { message ->
                            runOnUiThread {
                                if (!isFinishing) binding.statusText.text = "認識エラー：$message"
                            }
                        }
                    )
                } catch (error: Exception) {
                    binding.statusText.text = "モデル初期化エラー：${error.message}"
                }
            }

            if (handEngine != null) {
                analysis.setAnalyzer(cameraExecutor) { image ->
                    handEngine?.analyze(image) ?: image.close()
                }
            }

            try {
                provider.unbindAll()
                if (handEngine != null) {
                    provider.bindToLifecycle(this, selector, preview, analysis)
                    binding.statusText.text = "完全ローカル：MediaPipe両手ランドマーク解析中"
                } else {
                    provider.bindToLifecycle(this, selector, preview)
                    binding.statusText.text =
                        "カメラ起動済み。models/hand_landmarker.task を配置すると手の解析を開始します。"
                }
            } catch (error: Exception) {
                binding.statusText.text = "カメラ起動エラー：${error.message}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        handEngine?.close()
        handEngine = null
        if (::cameraExecutor.isInitialized) cameraExecutor.shutdown()
        super.onDestroy()
    }
}
