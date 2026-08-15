package com.mingzhiyuzi.awai.main.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentMessageBinding

/**
 * 消息页面
 */
class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding: FragmentMessageBinding
        get() = requireNotNull(_binding)

    private val messageViewModel: MessageViewModel by viewModels()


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

}