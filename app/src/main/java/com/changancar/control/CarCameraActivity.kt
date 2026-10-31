package com.changancar.control

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.changancar.control.api.CarApiClient
import com.changancar.control.databinding.ActivityCarCameraBinding
import com.changancar.control.model.*
import kotlinx.coroutines.launch

class CarCameraActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCarCameraBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCarCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupClickListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.ivGallery.setOnClickListener {
            Toast.makeText(this, "相册功能开发中", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClickListeners() {
        binding.btnCameraIn.setOnClickListener { doCameraControl("车内拍照", ControlCommand.CAMERA_IN) }
        binding.btnCameraOut.setOnClickListener { doCameraControl("车外拍照", ControlCommand.CAMERA_OUT) }
    }

    // ================================================================
    // 拍照控车流程
    // ================================================================

    private fun doCameraControl(actionName: String, command: ControlCommand) {
        val user = CarControlApplication.getInstance().currentUser ?: run {
            showToast("请先登录并选择车辆"); return
        }
        val carId = user.selectedCarId.ifEmpty {
            showToast("请先登录并选择车辆"); return
        }

        showToast("正在${actionName}...")
        
        lifecycleScope.launch {
            try {
                val execResult = CarApiClient.executeCommand(user.token, carId, command.cmdType)
                if (execResult.isSuccess) {
                    val ctrl = execResult.getOrNull()
                    if (ctrl != null && ctrl.success) {
                        showToast("${actionName}指令已发送，照片将在1-2分钟后返回")
                    } else {
                        showToast("${actionName}失败: ${ctrl?.message ?: "未知错误"}")
                    }
                } else {
                    val errMsg = execResult.exceptionOrNull()?.message ?: "指令执行失败"
                    showToast("${actionName}失败: $errMsg")
                }
            } catch (e: Exception) {
                showToast("${actionName}失败: ${e.message}")
            }
        }
    }

    private fun showGlobalLoading(show: Boolean) {
        binding.pbGlobal.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnCameraIn.isEnabled = !show
        binding.btnCameraOut.isEnabled = !show
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
