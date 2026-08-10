package com.mingzhiyuzi.awai.main.feed

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.mingzhiyuzi.awai.AwaiApplication
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentFeedBinding
import com.mingzhiyuzi.awai.main.feed.adapter.PostAdapter
import com.mingzhiyuzi.awai.main.feed.data.FeedRepository
import com.mingzhiyuzi.awai.postdetail.PostDetailActivity

/**
 * 动态页面
 */
class FeedFragment : Fragment() {

    companion object {
        private const val TAG = "FeedFragment"
    }

    private val feedViewModel: FeedViewModel by viewModels {

        val application = requireActivity().application as AwaiApplication

        FeedViewModel.Factory(application.appContainer.feedRepository)
    }

    private var _binding: FragmentFeedBinding? = null
    private val binding: FragmentFeedBinding
        get() = requireNotNull(_binding)

    /**
     * StartActivityForResult() 是通用 Contract，输入是 Intent，
     * 输出是 ActivityResult。它不知道、更不限制目标一定是 PostDetailActivity
     * 1. FeedFragment 注册 postDetailLauncher
     *    → 系统为这个 launcher 分配内部标识
     *
     * 真正绑定 postDetailLauncher 到 PostDetailActivity 的 Intent 中
     * 2. postDetailLauncher.launch(postDetailIntent)
     *    → 系统启动 Intent 指向的 PostDetailActivity
     *    → 同时记录：这次启动来自 postDetailLauncher
     *
     * 3. PostDetailActivity 调用 setResult(...)
     *    → 系统暂存 Result Intent
     *
     * 4. PostDetailActivity finish()
     *    → 系统按第 2 步记录的 launcher，
     *      将 ActivityResult 回调给 FeedFragment
     */
    private val postDetailLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if(result.resultCode == Activity.RESULT_OK) {

                result.data?.let { data ->
                    val postId = data.getIntExtra(
                        PostDetailActivity.EXTRA_RESULT_POST_ID,
                        -1
                    )

                    if(postId == -1) {
                        return@let
                    }

                    feedViewModel.updatePostLike(
                        postId = postId,
                        isLiked = data.getBooleanExtra(
                            PostDetailActivity.EXTRA_RESULT_IS_LIKED,
                            false
                        ),
                        likeCount = data.getIntExtra(
                            PostDetailActivity.EXTRA_RESULT_LIKE_COUNT,
                            0
                        )
                    )
                }

            }
        }

    private val postAdapter = PostAdapter(
        onPostClick = { postId ->
            postDetailLauncher.launch(
                PostDetailActivity.createIntent(requireContext(), postId)
            )
        },
        onLikeClick = { postId ->
            feedViewModel.toggleLike(postId)
        },
        onImageClick = { postId, index ->
            Toast.makeText(requireContext(), getString(R.string.post_image_clicked, postId, index+1), Toast.LENGTH_SHORT).show()
        }
    )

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
        setUpRecyclerView()
        setUpObservers()
        setUpRefresh()
        setUpClicks()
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
        binding.feedRecyclerView.adapter = null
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

    // region init
    private fun setUpObservers() {
        feedViewModel.uiState.observe(viewLifecycleOwner) { state ->
            renderState(state)
        }

        feedViewModel.uiEvent.observe(viewLifecycleOwner) { event ->

            val value = event.getValueIfNotHandled() ?: return@observe

            when(value) {
                FeedUiEvent.REFRESH_FAILED -> {
                    showMessage(R.string.feed_refresh_failed)
                }
                FeedUiEvent.LOAD_MORE_FAILED -> {
                    showMessage(R.string.feed_load_more_failed)
                }
                FeedUiEvent.SHOWING_CACHED_DATA -> {
                    showMessage(R.string.feed_showing_cached_data)
                }
            }

        }

    }

    private fun showMessage(messageRes: Int, duration: Int = Snackbar.LENGTH_SHORT) {

        Snackbar.make(binding.root, messageRes, duration).show()

    }

    private fun renderState(state: FeedUiState) {
        postAdapter.submitList(state.posts)

        val isInitialError =
            state.loadError == FeedLoadError.INITIAL &&
                    state.posts.isEmpty()

        val isEmpty =
            !state.isInitialLoading &&
                    state.loadError == null &&
                    state.posts.isEmpty()

        val hasContent = state.posts.isNotEmpty()

        binding.initialLoadingProgress.isVisible =
            state.isInitialLoading

        binding.feedInitialErrorLayout.isVisible =
            isInitialError

        binding.feedEmptyText.isVisible =
            isEmpty

        binding.feedSwipeRefreshLayout.isVisible =
            hasContent

        binding.feedSwipeRefreshLayout.isRefreshing =
            state.isRefreshing

        binding.loadMoreProgress.isVisible =
            hasContent && state.isLoadingMore
    }

    private fun setUpRefresh() {
        binding.feedSwipeRefreshLayout.setOnRefreshListener {
            feedViewModel.refresh()
        }
    }

    private fun setUpClicks() {
        binding.feedRetryButton.setOnClickListener {
            feedViewModel.retry()
        }
    }
    // endregion

    // region recycleView
    private fun setUpRecyclerView() {
        val layoutManager = LinearLayoutManager(requireContext())
        binding.feedRecyclerView.layoutManager = layoutManager
        binding.feedRecyclerView.adapter = postAdapter
        binding.feedRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0) {
                    return
                }


                val lastVisiblePosition =
                    layoutManager.findLastVisibleItemPosition()

                val itemCount = layoutManager.itemCount
                val preloadThreshold = 1

                if (
                    itemCount > 0 &&
                    lastVisiblePosition >= itemCount - 1 - preloadThreshold
                ) {
                    feedViewModel.loadMore()
                }

            }
        })
    }
    // endregion



}