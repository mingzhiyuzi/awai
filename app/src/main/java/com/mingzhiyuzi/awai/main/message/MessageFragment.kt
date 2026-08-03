package com.mingzhiyuzi.awai.main.message

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentMessageBinding

/**
 * 消息页面
 */
class MessageFragment : Fragment() {

    private val TAG = "MessageFragment"
    private var _binding: FragmentMessageBinding? = null
    private val binding: FragmentMessageBinding
        get() = requireNotNull(_binding)

    private val mainHandler = Handler(Looper.getMainLooper())
    private val incomingMessageRunnable = Runnable {
        unreadMessageCount++
        binding.unreadMessageCountText.text =
            getString(R.string.unread_message_count, unreadMessageCount)
        binding.messageStatusText.text = getString(R.string.message_received)
    }

    private var unreadMessageCount = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initListeners()
    }

    private fun initView() {
        binding.unreadMessageCountText.text =
            getString(R.string.unread_message_count, unreadMessageCount)
    }

    private fun initListeners() {
        binding.messageReceiveButton.setOnClickListener {
            // 加载中消息提示
            binding.messageStatusText.text =
                getString(R.string.message_waiting)

            mainHandler.postDelayed(incomingMessageRunnable, 2000)
        }
        binding.messageCancelButton.setOnClickListener {
            cancelIncomingMessage()
            binding.messageStatusText.text = getString(R.string.message_cancelled)
        }
    }

    // region handler
    private fun cancelIncomingMessage() {
        mainHandler.removeCallbacks(incomingMessageRunnable)
    }
    // endregion

    override fun onDestroyView() {
        cancelIncomingMessage()
        _binding = null
        super.onDestroyView()
    }

}