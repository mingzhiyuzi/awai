package com.mingzhiyuzi.awai.postdetail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.mingzhiyuzi.awai.AwaiApplication
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ActivityPostDetailBinding
import com.mingzhiyuzi.awai.main.feed.adapter.PostAdapter
import com.mingzhiyuzi.awai.model.Comment
import com.mingzhiyuzi.awai.model.Post
import com.mingzhiyuzi.awai.postdetail.adapter.CommentAdapter
import com.mingzhiyuzi.awai.postdetail.adapter.CommentHeaderAdapter

class PostDetailActivity : AppCompatActivity() {

    companion object {
        private const val EXTRA_POST_ID = "extra_post_id"
        private const val INVALID_POST_ID = -1

        const val EXTRA_RESULT_POST_ID = "extra_result_post_id"
        const val EXTRA_RESULT_IS_LIKED = "extra_result_is_liked"
        const val EXTRA_RESULT_LIKE_COUNT = "extra_result_like_count"

        fun createIntent(
            context: Context,
            postId: Int
        ): Intent {

            return Intent(context, PostDetailActivity::class.java)
                .putExtra(EXTRA_POST_ID, postId)

        }
    }

    private lateinit var binding: ActivityPostDetailBinding

    private val postId: Int by lazy {
        intent.getIntExtra(
            EXTRA_POST_ID,
            INVALID_POST_ID
        )
    }

    private val postDetailViewModel: PostDetailViewModel by viewModels {

        val application = this.application as AwaiApplication

        PostDetailViewModel.Factory(postId,application.appContainer.feedRepository,application.appContainer.commentRepository)
    }

    private val postAdapter = PostAdapter(
        onPostClick = {
        },
        onLikeClick = { postId ->
            postDetailViewModel.toggleLike(postId)
        },
        onImageClick = { postId, index ->
            Toast.makeText(this, getString(R.string.post_image_clicked, postId, index+1), Toast.LENGTH_SHORT).show()
        }
    )
    private val commentHeaderAdapter = CommentHeaderAdapter()
    private val commentAdapter = CommentAdapter(
        onCommentClick = {
            postDetailViewModel.selectReplyTarget(it)
        }
    )
    private val postDetailAdapter = ConcatAdapter(
        postAdapter,
        commentHeaderAdapter,
        commentAdapter
    )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPostDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyWindowInsets()

        if (postId == INVALID_POST_ID) {
            finish()
            return
        }

        initListeners()
        setUpRecyclerView()
        initObservers()
    }


    private fun applyWindowInsets() {
        val initialPaddingLeft = binding.main.paddingLeft
        val initialPaddingTop = binding.main.paddingTop
        val initialPaddingRight = binding.main.paddingRight
        val initialPaddingBottom = binding.main.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(
            binding.main
        ) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )
            val ime = insets.getInsets(
                WindowInsetsCompat.Type.ime()
            )

            view.setPadding(
                initialPaddingLeft + systemBars.left,
                initialPaddingTop + systemBars.top,
                initialPaddingRight + systemBars.right,
                initialPaddingBottom + maxOf(
                    systemBars.bottom,
                    ime.bottom
                )
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.main)
    }

    private fun initListeners() {
        binding.postDetailToolbar.setNavigationOnClickListener {
            finish()
        }
        binding.postDetailRetryButton.setOnClickListener {
            postDetailViewModel.retry()
        }

        binding.cancelReplyButton.setOnClickListener {
            postDetailViewModel.cancelReply()
        }

        binding.sendCommentButton.setOnClickListener {
            postDetailViewModel.publishComment(
                binding.commentInputEditText.text?.toString().orEmpty()
            )
        }

    }

    // region observer
    private fun initObservers() {


        postDetailViewModel.uiState.observe(this) { state ->

            val isContentVisible =
                !state.isLoading &&
                        !state.isError &&
                        state.post != null

            binding.postDetailLoadingProgress.isVisible =
                state.isLoading

            binding.postDetailRecyclerView.isVisible =
                isContentVisible

            binding.postDetailErrorLayout.isVisible =
                state.isError

            binding.cancelReplyButton.isVisible =
                state.replyTarget != null

            binding.sendCommentButton.isEnabled =
                isContentVisible && !state.isSendingComment

            binding.commentInputEditText.isEnabled =
                isContentVisible && !state.isSendingComment

            binding.commentInputEditText.hint =
                state.replyTarget?.let { replyTarget ->
                    getString(R.string.reply_to_user_hint, replyTarget.author.displayName)
                } ?: getString(R.string.comment_input_hint)

            postAdapter.submitList(state.post?.let { listOf(it) } ?: emptyList())

            /**
             * 把当前详情页这条动态的最新点赞数据预先放到 Activity 的返回结果里
             * 等价于：
             * state.post?.let { updateResult(it) }
             */
            state.post?.let(::updateResult)

            commentHeaderAdapter.updateCommentCount(state.comments.size)
            commentAdapter.submitList(state.comments)

        }

        postDetailViewModel.event.observe(this) { event ->
            event.getContentIfNotHandled()?.let { postDetailEvent ->
                when (postDetailEvent) {
                    PostDetailEvent.CommentPublished -> {
                        binding.commentInputEditText.setText("")
                        binding.commentInputEditText.clearFocus()

                        WindowCompat.getInsetsController(window, binding.root)
                            .hide(WindowInsetsCompat.Type.ime())
                    }
                    is PostDetailEvent.CommentPublishFailed -> {
                        Toast.makeText(
                            this,
                            postDetailEvent.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    PostDetailEvent.RequestCommentInputFocus -> {
                        // 让输入框获取焦点
                        binding.commentInputEditText.requestFocus()

                        // 弹出键盘
                        WindowCompat.getInsetsController(
                            window,
                            binding.root
                        ).show(WindowInsetsCompat.Type.ime())

                    }
                }
            }
        }

    }
    // endregion

    // region recyclerView
    private fun setUpRecyclerView() {
        binding.postDetailRecyclerView.layoutManager =
            LinearLayoutManager(this)

        binding.postDetailRecyclerView.adapter =
            postDetailAdapter

    }
    // endregion

    // region Activity Result API
    private fun updateResult(post: Post) {
        val resultIntent = Intent()
            .putExtra(EXTRA_RESULT_POST_ID, post.id)
            .putExtra(EXTRA_RESULT_IS_LIKED, post.isLiked)
            .putExtra(EXTRA_RESULT_LIKE_COUNT, post.likeCount)
        setResult(RESULT_OK, resultIntent)
    }
    // endregion

}