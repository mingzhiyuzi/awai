package com.mingzhiyuzi.awai.main.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mingzhiyuzi.awai.databinding.FragmentFeedBinding

/**
 * 动态页面
 */
class FeedFragment : Fragment() {

    private val feedViewModel: FeedViewModel by viewModels()

    private var _binding: FragmentFeedBinding? = null
    private val binding: FragmentFeedBinding
        get() = requireNotNull(_binding)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupObservers()
    }

    private fun setupListeners() {
        binding.feedRefreshButton.setOnClickListener {
            feedViewModel.refreshFeed()
        }
    }

    private fun setupObservers() {
        feedViewModel.uiState.observe(viewLifecycleOwner) { uiState ->
            binding.feedStatusText.text = uiState.statusMessage
            binding.feedRefreshCountText.text = uiState.refreshCount.toString()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

}