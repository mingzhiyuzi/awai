package com.mingzhiyuzi.awai.main.feed

import android.content.Context
import android.os.Bundle
import android.util.Log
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

    companion object {
        private const val TAG = "FeedFragment"
    }

    private val feedViewModel: FeedViewModel by viewModels()

    private var _binding: FragmentFeedBinding? = null
    private val binding: FragmentFeedBinding
        get() = requireNotNull(_binding)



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


    /**
     * Fragment 生命周期
     * onAttach()
     * onCreate()
     * onCreateView()
     * onViewCreated()
     * onStart()
     * onResume()
     * onPause()
     * onStop()
     * onDestroyView()
     * onDestroy()
     * onDetach()
     */
    // region Fragment生命周期
    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(TAG, "Fragment onAttach")
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "Fragment onCreate")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "View onCreateView")
        _binding = FragmentFeedBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d(TAG, "View onViewCreated")
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupObservers()
    }
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "Fragment onStart")
    }
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "Fragment onResume")
    }
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "Fragment onPause")
    }
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "Fragment onStop")
    }
    override fun onDestroyView() {
        Log.d(TAG, "View onDestroyView")
        _binding = null
        super.onDestroyView()
    }
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Fragment onDestroy")
    }
    override fun onDetach() {
        Log.d(TAG, "Fragment onDetach")
        super.onDetach()
    }
    // endregion

}