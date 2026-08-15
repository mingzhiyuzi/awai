package com.mingzhiyuzi.awai.main.message

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentMessageBinding
import com.mingzhiyuzi.awai.main.message.service.MessageConnectionService

/**
 * 消息页面
 */
class MessageFragment : Fragment() {

    companion object {
        private const val TAG = "MessageFragment"
    }

    private var _binding: FragmentMessageBinding? = null
    private val binding: FragmentMessageBinding
        get() = requireNotNull(_binding)

    private val messageViewModel: MessageViewModel by viewModels()

    // service
    private var messageConnectionService: MessageConnectionService? = null
    private var isConnectionBound = false     // 已成功绑定

    private val messageConnection = object : ServiceConnection {
        override fun onServiceConnected(
            name: ComponentName?,
            service: IBinder
        ) {

            val binder = service as MessageConnectionService.LocalBinder

            messageConnectionService = binder.getService()
            Log.d(TAG, "消息连接服务已连接")
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            messageConnectionService = null
            Log.d(TAG, "消息连接服务已断开")
        }


    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        bindMessageConnectionService()
    }

    // 解绑应在 super.onPause() 前执行，语义上表示“页面即将不再可交互，先释放此页面需要的连接”
    override fun onPause() {
        unbindMessageConnectionService()
        super.onPause()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListeners()
        initObserve()
    }

    private fun initListeners() {
        binding.messageReceiveButton.setOnClickListener {
            // 加载中消息提示
            messageViewModel.receiveMessage()
        }
        binding.messageCancelButton.setOnClickListener {
            messageViewModel.cancelReceiveMessage()
        }
    }

    private fun initObserve() {

        messageViewModel.uiState.observe(viewLifecycleOwner) { uiState ->
            binding.messageStatusText.text = getString(uiState.statusResId)

            binding.unreadMessageCountText.text =
                getString(
                    R.string.unread_message_count,
                    uiState.unreadCount
                )

            binding.messageReceiveButton.isEnabled = !uiState.isReceiving

            binding.messageCancelButton.isEnabled = uiState.isReceiving

        }

    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    // region service
    private fun bindMessageConnectionService() {

        if(isConnectionBound) {
            return
        }

        val intent = Intent(requireActivity(), MessageConnectionService::class.java)

        isConnectionBound = requireContext().bindService(
            intent,
            messageConnection,
            Context.BIND_AUTO_CREATE
        )

    }

    private fun unbindMessageConnectionService(){
        if (!isConnectionBound) {
            return
        }
        requireContext().unbindService(messageConnection)
        messageConnectionService = null
        isConnectionBound = false
    }
    // endregion

}