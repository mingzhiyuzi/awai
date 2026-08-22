package com.mingzhiyuzi.awai.main.profile

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mingzhiyuzi.awai.AwaiApplication
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentProfileBinding
import com.mingzhiyuzi.awai.login.LoginActivity
import com.mingzhiyuzi.awai.main.draft.PostDraftActivity
import com.mingzhiyuzi.awai.main.profile.service.AvatarUploadService

/**
 * 个人中心页面
 */
class ProfileFragment : Fragment() {

    private val profileViewModel: ProfileViewModel by viewModels()

    private var _binding: FragmentProfileBinding? = null
    private val binding: FragmentProfileBinding
        get() = requireNotNull(_binding)

    private val requestNotificationPermission =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                startAvatarUploadService()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.avatar_upload_notification_permission_required,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // 定义广播接收器
    private val avatarUploadFinishedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // 上传完成，更新UI
            if (intent.action == AvatarUploadService.ACTION_AVATAR_UPLOAD_FINISHED) {
                Toast.makeText(context, R.string.avatar_upload_finished, Toast.LENGTH_SHORT).show()
            }

        }

    }

    override fun onStart() {
        super.onStart()
        // 注册广播接收器
        ContextCompat.registerReceiver(
            requireContext(),
            avatarUploadFinishedReceiver,
            IntentFilter(AvatarUploadService.ACTION_AVATAR_UPLOAD_FINISHED),
            // RECEIVER_NOT_EXPORTED 很重要：这是本应用内部广播，不接受其他 App 发来的同名广播
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        // 注销广播接收器
        requireContext().unregisterReceiver(avatarUploadFinishedReceiver)
        super.onStop()
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListeners()
        initInterestTagListeners()
        initObserve()
    }

    private fun initListeners() {
        binding.logoutButton.setOnClickListener {
            logout()
        }
        binding.avatarProgressView.setOnClickListener {

            val nextProgress = binding.avatarProgressView.getAvatarProgress() + 0.1f

            val updateProgress = if (nextProgress > 1f) {
                0f
            } else {
                nextProgress
            }

            binding.avatarProgressView.setAvatarProgress(updateProgress)
        }

        binding.startAvatarUploadButton.setOnClickListener {
            val notificationPermissionGranted =
                Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                        ContextCompat.checkSelfPermission(
                            requireContext(),
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED

            if (notificationPermissionGranted) {
                startAvatarUploadService()
            } else {
                requestNotificationPermission.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }

        binding.openPostDraftButton.setOnClickListener {
            startActivity(Intent(requireContext(), PostDraftActivity::class.java))
        }

    }

    private fun initInterestTagListeners() {
        val tagLayout = binding.profileInterestTagLayout

        for (index in 0 until tagLayout.childCount) {
            tagLayout.getChildAt(index).setOnClickListener { tagView ->
                profileViewModel.toggleInterestTag(tagView.id)
            }
        }

    }

    private fun initObserve() {

        profileViewModel.uiState.observe(viewLifecycleOwner) { uiState ->
            val tagLayout = binding.profileInterestTagLayout
            for (index in 0 until tagLayout.childCount) {

                val tagView = tagLayout.getChildAt(index)
                tagView.isSelected = uiState.selectedInterestIds.contains(tagView.id)

            }

        }

    }


    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    // region 事件处理

    // region service相关
    private fun startAvatarUploadService() {
        val intent = Intent(
            requireContext(),
            AvatarUploadService::class.java
        )

        ContextCompat.startForegroundService(
            requireContext(),
            intent
        )
    }
    // endregion
    /**
     * 为什么使用 CLEAR_TASK
     * 如果只执行：
     * startActivity(Intent(...))
     * 主页可能仍在任务栈里。用户在登录页按返回，有可能再次回到已经退出的主页。
     * 现在的栈变化是：
     * 退出前：
     * Login已finish → MainActivity
     *
     * 退出时：
     * 清除整个旧任务栈
     * → 创建新的LoginActivity
     *
     * 退出后：
     * LoginActivity
     * 登录页按返回会离开应用，不会返回已退出的 MainActivity。
     *
     *
     */
    private fun logout() {

        val application = requireActivity().application as AwaiApplication

        application.appContainer.sessionStorage.clearSession()


        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            /**
             * 关闭所有已打开的页面，把登录页当作应用的第一个页面重新开始
             */
            flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
    // endregion

}