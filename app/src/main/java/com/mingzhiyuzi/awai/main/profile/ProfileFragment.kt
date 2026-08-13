package com.mingzhiyuzi.awai.main.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.mingzhiyuzi.awai.AwaiApplication
import com.mingzhiyuzi.awai.databinding.FragmentProfileBinding
import com.mingzhiyuzi.awai.login.LoginActivity

/**
 * 个人中心页面
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding: FragmentProfileBinding
        get() = requireNotNull(_binding)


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
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    // region 事件处理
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