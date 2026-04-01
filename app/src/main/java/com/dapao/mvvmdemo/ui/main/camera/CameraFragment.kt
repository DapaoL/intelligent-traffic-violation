package com.dapao.mvvmdemo.ui.main.camera

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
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
import com.dapao.mvvmdemo.utils.IntentStarter
import com.dapao.mvvmdemo.utils.ToastUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ???????????????????????????????????
 */
class CameraFragment : BaseFragment<FragmentCameraBinding, CameraViewModel>() {

    /**
     * CameraX ??????????????????
     */
    private var cameraProvider: ProcessCameraProvider? = null

    /**
     * ??????? Camera ????????????????
     */
    private var activeCamera: Camera? = null

    /**
     * ??????????????
     */
    private var imageCapture: ImageCapture? = null

    /**
     * ?????????????
     */
    private var currentLensFacing: Int = CameraSelector.LENS_FACING_BACK

    /**
     * ????????
     */
    private var torchEnabled = false

    /**
     * ??????????????????????
     */
    private var latestPhotoUri: Uri? = null

    /**
     * ?????????????????????
     */
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                viewModel.updateStatus("??????????????")
                startCameraPreview()
            } else {
                handlePermissionDenied()
            }
        }

    override fun getLayoutResId(): Int = R.layout.fragment_camera

    override fun getViewModelClass(): Class<CameraViewModel> = CameraViewModel::class.java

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

    override fun initData() {
        if (hasCameraPermission()) {
            startCameraPreview()
        }
    }

    /**
     * ????????????????????????
     */
    private fun ensureCameraPermissionAndStartPreview() {
        when {
            hasCameraPermission() -> {
                viewModel.updateStatus("??????????????")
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
     * ???????????????
     */
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * ?????????????????????
     */
    private fun showPermissionRationaleDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("??????")
            .setMessage("????????????????????????????????????")
            .setNegativeButton("????", null)
            .setPositiveButton("????") { _, _ ->
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
            .show()
    }

    /**
     * ????????????????????????????
     */
    private fun handlePermissionDenied() {
        viewModel.updateStatus("??????????????")
        if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            AlertDialog.Builder(requireContext())
                .setTitle("????????")
                .setMessage("???????????????????????????")
                .setNegativeButton("??", null)
                .setPositiveButton("???") { _, _ ->
                    openAppSettings()
                }
                .show()
        } else {
            ToastUtils.show("??????????????????")
        }
    }

    /**
     * ?????????????
     */
    private fun openAppSettings() {
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", requireContext().packageName, null)
            }
        )
    }

    /**
     * ?? CameraX ????????????????????????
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
                viewModel.updateStatus("???????????????????")
                ToastUtils.show("???????????")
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
                binding.previewOverlay.text = "???????"
                binding.previewOverlay.alpha = 0.0f
                viewModel.updateStatus(currentLensText() + "??????????????")
            }.onFailure { throwable ->
                activeCamera = null
                torchEnabled = false
                updateFlashButton(false)
                binding.previewOverlay.alpha = 1.0f
                binding.previewOverlay.text = "??????"
                viewModel.updateStatus("???????${throwable.message ?: "????"}")
                ToastUtils.show("????????")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    /**
     * ?????????????
     */
    private fun capturePhoto() {
        val capture = imageCapture
        if (capture == null) {
            ToastUtils.show("????????")
            viewModel.updateStatus("????????")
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

        viewModel.updateStatus("???????????...")
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(requireContext()),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri
                    latestPhotoUri = savedUri
                    renderThumbnail(savedUri)
                    viewModel.updateStatus("?????????????")
                    ToastUtils.show("???????????")
                }

                override fun onError(exception: ImageCaptureException) {
                    viewModel.updateStatus("?????${exception.message ?: "????"}")
                    ToastUtils.show("????")
                }
            }
        )
    }

    /**
     * ?????????????????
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
     * ???????????????????????
     */
    private fun toggleTorch() {
        val camera = activeCamera
        if (camera == null) {
            ToastUtils.show("????????")
            return
        }
        if (!camera.cameraInfo.hasFlashUnit()) {
            ToastUtils.show("??????????")
            viewModel.updateStatus(currentLensText() + "??????")
            updateFlashButton(false)
            return
        }
        torchEnabled = !torchEnabled
        camera.cameraControl.enableTorch(torchEnabled)
        updateFlashButton(true)
        viewModel.updateStatus(
            if (torchEnabled) "??????" else "??????"
        )
    }

    /**
     * ??????????????????
     */
    private fun updateFlashButton(hasFlashUnit: Boolean) {
        binding.btnToggleFlash.isEnabled = hasFlashUnit
        binding.btnToggleFlash.text = when {
            !hasFlashUnit -> "????????"
            torchEnabled -> "?????"
            else -> "?????"
        }
    }

    /**
     * ???????????????? CameraX ???
     */
    private fun switchCamera() {
        currentLensFacing = if (currentLensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        torchEnabled = false
        viewModel.updateStatus("?????${currentLensText()}")
        startCameraPreview()
    }

    /**
     * ????????????????
     */
    private fun currentLensText(): String {
        return if (currentLensFacing == CameraSelector.LENS_FACING_BACK) {
            "?????"
        } else {
            "?????"
        }
    }

    override fun onDestroyView() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        activeCamera = null
        imageCapture = null
        super.onDestroyView()
    }

    companion object {
        /**
         * ?????????
         */
        fun newInstance(): CameraFragment = CameraFragment()

        // 固定格式，所有 Fragment 都这么写
        fun start(any: Any) {
            IntentStarter.create(any).startFragment(CameraFragment::class.java)
        }
    }


}
