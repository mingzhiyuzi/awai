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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mingzhiyuzi.awai.AwaiApplication
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.FragmentFeedBinding
import com.mingzhiyuzi.awai.main.feed.adapter.FeedLoadStateAdapter
import com.mingzhiyuzi.awai.main.feed.adapter.FeedPagingAdapter
import com.mingzhiyuzi.awai.postdetail.PostDetailActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
            if (result.resultCode == Activity.RESULT_OK) {
                Log.d(TAG, "详情页操作完成，Paging 将从 Room 自动更新")
            }
        }

    private val feedPagingAdapter = FeedPagingAdapter(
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

    private val feedLoadStateAdapter = FeedLoadStateAdapter {
        feedPagingAdapter.retry()
    }

    // 给分页列表（Paging 3）添加一个“加载更多”的尾部（Footer）
    private val feedConcatAdapter =
        feedPagingAdapter.withLoadStateFooter(
            footer = feedLoadStateAdapter
        )

    private var hasShownRefreshCacheMessage = false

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
        viewLifecycleOwner.lifecycleScope.launch {

            /**
             * repeatOnLifecycle(Lifecycle.State.STARTED) { ... }
             * 作用：这是 生命周期的“开关”。它告诉协程：只有当生命周期状态 至少达到 STARTED（即页面可见，处于前台）时，
             * 才执行并保留块内的代码；一旦状态低于 STARTED（比如滑到后台或销毁），立即挂起（暂停） 块内的所有协程。
             *
             * 意义：这是 节省资源 的关键。当你滑到其他页面时，列表的滚动和渲染会立刻停止，不会在后台白白消耗 CPU 和电量。
             */
            viewLifecycleOwner.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                launch {
                    feedViewModel.pagedPosts.collectLatest { pagingData ->
                        feedPagingAdapter.submitData(pagingData)
                    }
                }

                launch {
                    feedPagingAdapter.loadStateFlow.collectLatest { loadStates ->
                        renderLoadState(loadStates)
                    }
                }
            }

        }

    }

    private fun renderLoadState(
        loadStates: CombinedLoadStates
    ) {
        val refreshState = loadStates.refresh
        val hasContent = feedPagingAdapter.itemCount > 0

        binding.initialLoadingProgress.isVisible =
            refreshState is LoadState.Loading && !hasContent

        binding.feedInitialErrorLayout.isVisible =
            refreshState is LoadState.Error && !hasContent

        binding.feedEmptyText.isVisible =
            refreshState is LoadState.NotLoading &&
                    !hasContent &&
                    loadStates.append.endOfPaginationReached

        binding.feedSwipeRefreshLayout.isVisible = hasContent

        binding.feedSwipeRefreshLayout.isRefreshing =
            refreshState is LoadState.Loading && hasContent

        when (refreshState) {
            is LoadState.Loading -> {
                hasShownRefreshCacheMessage = false
            }

            is LoadState.Error -> {
                if (
                    hasContent &&
                    !hasShownRefreshCacheMessage
                ) {
                    hasShownRefreshCacheMessage = true

                    Snackbar.make(
                        binding.root,
                        R.string.feed_refresh_failed_showing_cached_data,
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }

            else -> Unit
        }

    }


    private fun setUpRefresh() {
        binding.feedSwipeRefreshLayout.setOnRefreshListener {
            feedPagingAdapter.refresh()
        }
    }

    private fun setUpClicks() {
        binding.feedRetryButton.setOnClickListener {
            feedPagingAdapter.retry()
        }
    }
    // endregion

    // region recycleView
    private fun setUpRecyclerView() {
        binding.feedRecyclerView.layoutManager =
            LinearLayoutManager(requireContext())

        binding.feedRecyclerView.adapter = feedConcatAdapter
    }
    // endregion



}