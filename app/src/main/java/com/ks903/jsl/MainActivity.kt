package com.ks903.jsl

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.ks903.jsl.databinding.ActivityMainBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var cameraExecutor: ExecutorService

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
                    binding.resultText.text = "カメラで日本手話を認識します。"
                    binding.japaneseInput.isEnabled = false
                    binding.playSignButton.isEnabled = false
                }
                R.id.textToSignButton -> {
                    binding.resultText.text = "日本語を入力し、登録済み手話辞書から表示します。"
                    binding.japaneseInput.isEnabled = true
                    binding.playSignButton.isEnabled = false
                }
            }
        }

        binding.japaneseInput.isEnabled = false
        binding.playSignButton.setOnClickListener {
            Toast.makeText(this, "手話動画辞書は次の実装段階で追加します。", Toast.LENGTH_SHORT).show()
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
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, selector, preview)
                binding.statusText.text =
                    "カメラ起動済み。手話認識モデルを配置するとランドマーク解析を有効化できます。"
            } catch (error: Exception) {
                binding.statusText.text = "カメラ起動エラー: ${error.message}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::cameraExecutor.isInitialized) cameraExecutor.shutdown()
    }
}
