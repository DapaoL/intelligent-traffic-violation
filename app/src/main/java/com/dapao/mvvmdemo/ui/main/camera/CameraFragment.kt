package com.dapao.mvvmdemo.ui.main.camera

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Base64
import android.util.Log
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.dapao.mvvmdemo.R
import com.dapao.mvvmdemo.base.BaseFragment
import com.dapao.mvvmdemo.databinding.FragmentCameraBinding
import com.dapao.mvvmdemo.ui.main.home.DetailFragment.Companion.TAG
import com.dapao.mvvmdemo.utils.IntentStarter
import com.dapao.mvvmdemo.utils.ToastUtils
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 相机页面 Fragment。
 *
 * 功能：相机预览、拍照保存到相册、切换前后摄像头、闪光灯控制，
 * 拍照后自动并行调用百度 OCR 车牌识别和车辆型号识别接口。
 */
class CameraFragment : BaseFragment<FragmentCameraBinding, CameraViewModel>() {

    /** CameraX 相机提供者，用于绑定/解绑相机用例 */
    private var cameraProvider: ProcessCameraProvider? = null

    /** 当前绑定的 Camera 实例，用于控制闪光灯等 */
    private var activeCamera: Camera? = null

    /** 拍照用例，用于执行拍照操作 */
    private var imageCapture: ImageCapture? = null

    /** 当前使用的镜头方向（后置/前置） */
    private var currentLensFacing: Int = CameraSelector.LENS_FACING_BACK

    /** 闪光灯（手电筒模式）是否已开启 */
    private var torchEnabled = false

    /** 最近一次拍照保存的 Uri，用于缩略图展示 */
    private var latestPhotoUri: Uri? = null

    /**
     * 相机权限请求回调。
     * 授权成功则启动预览，否则处理拒绝逻辑。
     */
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                viewModel.updateStatus("权限已授予，启动预览")
                startCameraPreview()
            } else {
                handlePermissionDenied()
            }
        }

    /** 返回当前 Fragment 对应的布局资源 ID */
    override fun getLayoutResId(): Int = R.layout.fragment_camera

    /** 返回当前 Fragment 绑定的 ViewModel 类型 */
    override fun getViewModelClass(): Class<CameraViewModel> = CameraViewModel::class.java

    /**
     * 初始化视图：绑定 ViewModel、设置各按钮点击事件。
     */
    override fun initView(savedInstanceState: Bundle?) {
        binding.viewModel = viewModel
        binding.btnCameraAction.setOnClickListener {
            ensureCameraPermissionAndStartPreview()
        }
        binding.btnCapture.setOnClickListener {
            capturePhoto()
        }
        binding.btnSwitchCamera.setOnClickListener {
            switchCamera()
        }
        binding.btnToggleFlash.setOnClickListener {
            toggleTorch()
        }
        renderThumbnail(null)
        updateFlashButton(false)
    }

    /**
     * 初始化数据：检查权限并启动预览，注册识别结果的观察者。
     */
    override fun initData() {
        if (hasCameraPermission()) {
            startCameraPreview()
        }
        observeOcrResult()
        observeCarTypeResult()
    }

    /**
     * 观察车牌识别结果。
     * 识别成功时显示车牌号和颜色，失败时隐藏结果区域。
     */
    private fun observeOcrResult() {
        viewModel.ocrResult.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            if (response.isSuccess) {
                val plate = response.wordsResult!!
                binding.tvOcrResultLabel.visibility = View.VISIBLE
                binding.tvOcrResult.visibility = View.VISIBLE
                binding.tvOcrResult.text = "${plate.number}（${plate.color}）"
            } else {
                binding.tvOcrResultLabel.visibility = View.GONE
                binding.tvOcrResult.visibility = View.GONE
            }
        }
    }

    /**
     * 观察车辆型号识别结果。
     * 识别成功时显示车型名称、年款和车身颜色，失败时隐藏结果区域。
     */
    private fun observeCarTypeResult() {
        viewModel.carTypeResult.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            if (response.isSuccess) {
//                Log.d(TAG, "observeCarTypeResult: ${response.toString()}")
                val top = response.topResult!!
                binding.tvCarTypeResultLabel.visibility = View.VISIBLE
                binding.tvCarTypeResult.visibility = View.VISIBLE
                val info = buildString {
                    Log.d(TAG, "observeCarTypeResult: ${response.toString()}")
                    append(top.name)
                    if (!top.year.isNullOrEmpty()) append("（${top.year}）")
                    if (!response.colorResult.isNullOrEmpty()) append("  ${response.colorResult}")
                }
                binding.tvCarTypeResult.text = info
            } else {
                binding.tvCarTypeResultLabel.visibility = View.GONE
                binding.tvCarTypeResult.visibility = View.GONE
            }
        }
    }

    /**
     * 检查相机权限并启动预览。
     * - 已授权：直接启动预览
     * - 需要说明理由：弹出说明对话框
     * - 其他情况：直接发起权限请求
     */
    private fun ensureCameraPermissionAndStartPreview() {
        when {
            hasCameraPermission() -> {
                viewModel.updateStatus("权限已授予，启动预览")
                startCameraPreview()
            }

            shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) -> {
                showPermissionRationaleDialog()
            }

            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    /**
     * 检查是否已拥有相机权限。
     *
     * @return true 表示已授权
     */
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 显示相机权限说明对话框，告知用户为何需要相机权限。
     */
    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("需要权限")
            .setMessage("拍照功能需要使用相机权限，请授予相机权限。")
            .setNegativeButton("取消", null)
            .setPositiveButton("授权") { _, _ ->
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .show()
    }

    /**
     * 处理权限被拒绝的情况。
     * 如果用户勾选了「不再询问」，引导其前往系统设置手动开启权限。
     */
    private fun handlePermissionDenied() {
        viewModel.updateStatus("相机权限被拒绝")
        if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            AlertDialog.Builder(requireContext())
                .setTitle("权限被禁用")
                .setMessage("请在系统设置中手动开启相机权限。")
                .setNegativeButton("取消", null)
                .setPositiveButton("去设置") { _, _ ->
                    openAppSettings()
                }
                .show()
        } else {
            ToastUtils.show("相机权限被拒绝，无法拍照")
        }
    }

    /**
     * 打开当前应用的系统设置页面，供用户手动开启权限。
     */
    private fun openAppSettings() {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
        )
    }

    /**
     * 启动 CameraX 相机预览。
     * 绑定 Preview 和 ImageCapture 用例到生命周期，配置镜头方向。
     * 绑定成功后更新闪光灯按钮状态和预览遮罩。
     */
    private fun startCameraPreview() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val provider = cameraProviderFuture.get()
            cameraProvider = provider

            val preview = Preview.Builder()
                .build()
                .also { useCase ->
                    useCase.surfaceProvider = binding.previewView.surfaceProvider
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.Builder()
                .requireLensFacing(currentLensFacing)
                .build()

            if (!provider.hasCamera(cameraSelector)) {
                currentLensFacing = CameraSelector.LENS_FACING_BACK
                viewModel.updateStatus("当前设备不支持该镜头方向")
                ToastUtils.show("该镜头不可用")
                return@addListener
            }

            runCatching {
                provider.unbindAll()
                provider.bindToLifecycle(
                    viewLifecycleOwner,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            }.onSuccess { camera ->
                activeCamera = camera
                torchEnabled = false
                updateFlashButton(camera.cameraInfo.hasFlashUnit())
                binding.previewOverlay.text = "预览中"
                binding.previewOverlay.alpha = 0.0f
                viewModel.updateStatus(currentLensText() + " 预览已启动")
            }.onFailure { throwable ->
                activeCamera = null
                torchEnabled = false
                updateFlashButton(false)
                binding.previewOverlay.alpha = 1.0f
                binding.previewOverlay.text = "预览失败"
                viewModel.updateStatus("启动失败：${throwable.message ?: "未知错误"}")
                ToastUtils.show("相机启动失败")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    /**
     * 执行拍照操作。
     * 将照片保存到系统相册（Pictures/MvvmDemo 目录），
     * 保存成功后更新缩略图，并调用 ViewModel 同时识别车牌和车型。
     */
    private fun capturePhoto() {
        val capture = imageCapture
        if (capture == null) {
            ToastUtils.show("相机未就绪")
            viewModel.updateStatus("相机未就绪，无法拍照")
            return
        }

        val fileName = "IMG_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
            .format(Date()) + ".jpg"
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/MvvmDemo")
            }
        }
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            requireContext().contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        ).build()

        viewModel.updateStatus("正在拍照保存...")
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                /** 拍照保存成功：更新缩略图，转 Base64 后并行识别车牌和车型 */
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri
                    latestPhotoUri = savedUri
                    renderThumbnail(savedUri)
                    viewModel.updateStatus("拍照成功，正在识别车牌和车型...")
                    ToastUtils.show("照片已保存")
                    savedUri?.let { uri ->
                        val base64 = uriToBase64(uri)
                        if (base64 != null) {
                            viewModel.recognizeAll(base64)
                        } else {
                            viewModel.updateStatus("图片读取失败，无法识别")
                        }
                    }
                }

                /** 拍照失败回调 */
                override fun onError(exception: ImageCaptureException) {
                    viewModel.updateStatus("拍照失败：${exception.message ?: "未知错误"}")
                    ToastUtils.show("拍照失败")
                }
            }
        )
    }

    /**
     * 渲染最近拍摄照片的缩略图。
     *
     * @param photoUri 照片的 Uri，为 null 时隐藏缩略图区域
     */
    private fun renderThumbnail(photoUri: Uri?) {
        if (photoUri == null) {
            binding.ivLastPhoto.visibility = View.GONE
            binding.tvLastPhotoLabel.visibility = View.GONE
            return
        }
        binding.ivLastPhoto.visibility = View.VISIBLE
        binding.tvLastPhotoLabel.visibility = View.VISIBLE
        binding.ivLastPhoto.setImageURI(null)
        binding.ivLastPhoto.setImageURI(photoUri)
    }

    /**
     * 切换闪光灯（手电筒模式）的开关状态。
     * 如果当前镜头不支持闪光灯则提示用户。
     */
    private fun toggleTorch() {
        val camera = activeCamera
        if (camera == null) {
            ToastUtils.show("相机未就绪")
            return
        }
        if (!camera.cameraInfo.hasFlashUnit()) {
            ToastUtils.show("当前镜头不支持闪光灯")
            viewModel.updateStatus(currentLensText() + " 无闪光灯")
            updateFlashButton(false)
            return
        }
        torchEnabled = !torchEnabled
        camera.cameraControl.enableTorch(torchEnabled)
        updateFlashButton(true)
        viewModel.updateStatus(
            if (torchEnabled) "闪光灯已开启" else "闪光灯已关闭"
        )
    }

    /**
     * 根据闪光灯状态更新按钮的文字和可用性。
     *
     * @param hasFlashUnit 当前镜头是否支持闪光灯
     */
    private fun updateFlashButton(hasFlashUnit: Boolean) {
        binding.btnToggleFlash.isEnabled = hasFlashUnit
        binding.btnToggleFlash.text = when {
            !hasFlashUnit -> "无闪光灯"
            torchEnabled -> "关闭闪光灯"
            else -> "开启闪光灯"
        }
    }

    /**
     * 切换前后摄像头，切换后重新启动 CameraX 预览。
     */
    private fun switchCamera() {
        currentLensFacing = if (currentLensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        torchEnabled = false
        viewModel.updateStatus("切换到${currentLensText()}")
        startCameraPreview()
    }

    /**
     * 获取当前镜头方向的中文描述。
     *
     * @return "后置镜头" 或 "前置镜头"
     */
    private fun currentLensText(): String {
        return if (currentLensFacing == CameraSelector.LENS_FACING_BACK) {
            "后置镜头"
        } else {
            "前置镜头"
        }
    }

    /**
     * 将相册 Uri 转换为 Base64 字符串，压缩到百度 OCR 接口要求的大小（≤4MB）。
     * 先以 quality=80 压缩，若仍超过 4MB 则降到 quality=50。
     *
     * @param uri 照片在系统相册中的 Uri
     * @return Base64 字符串，读取失败返回 null
     */
    private fun uriToBase64(uri: Uri): String? {
        return runCatching {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
                ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            val out = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            if (out.size() > 4 * 1024 * 1024) {
                out.reset()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 50, out)
            }
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    /**
     * Fragment 视图销毁时释放相机资源，避免内存泄漏。
     */
    override fun onDestroyView() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        activeCamera = null
        imageCapture = null
        super.onDestroyView()
    }

    companion object {
        /** 创建 CameraFragment 新实例 */
        fun newInstance(): CameraFragment = CameraFragment()

        /**
         * 启动 CameraFragment 页面。
         * 固定格式，所有 Fragment 都这么写。
         *
         * @param any Activity 或 Fragment 等上下文对象
         */
        fun start(any: Any) {
            IntentStarter.create(any).startFragment(CameraFragment::class.java)
        }
    }
}
