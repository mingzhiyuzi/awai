package com.mingzhiyuzi.awai.main.feed.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ItemPostImageGridBinding
import com.mingzhiyuzi.awai.databinding.ItemPostSingleImageBinding
import com.mingzhiyuzi.awai.databinding.ItemPostTextBinding
import com.mingzhiyuzi.awai.main.feed.formatter.PostTimeFormatter
import com.mingzhiyuzi.awai.model.Post

private data class PagingLikePayload(
    val isLiked: Boolean,
    val likeCount: Int
)

private val POST_DIFF_CALLBACK = object : DiffUtil.ItemCallback<Post>() {
    override fun getChangePayload(
        oldItem: Post,
        newItem: Post
    ): Any? {
        /**
         * 若只有isLiked和likeCount发生变化，则返回Payload，否则返回null
         * 返回Payload表示只刷新isLiked和likeCount，不刷新其他字段
         * 返回null表示刷新所有字段
         */
        val onlyLikeChanged = oldItem.copy(
            isLiked = newItem.isLiked,
            likeCount = newItem.likeCount
        ) == newItem

        return if (onlyLikeChanged) {
            PagingLikePayload(
                isLiked = newItem.isLiked,
                likeCount = newItem.likeCount
            )
        } else {
            null
        }

    }

    override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem == newItem
    }
}

class FeedPagingAdapter(
    private val onPostClick: (postId: Int) -> Unit,
    private val onLikeClick: (postId: Int) -> Unit,
    private val onImageClick: (postId: Int, index: Int) -> Unit
) :
    PagingDataAdapter<Post, RecyclerView.ViewHolder>(POST_DIFF_CALLBACK) {

    companion object {
        private const val VIEW_POST_TEXT = 0
        private const val VIEW_POST_SINGLE_IMAGE = 1
        private const val VIEW_POST_IMAGE_GRID = 2
        private const val TAG = "PostAdapter"
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_POST_TEXT -> {
                val binding = ItemPostTextBinding.inflate(inflater, parent, false)
                TextPostViewHolder(binding, onPostClick, onLikeClick)
            }

            VIEW_POST_SINGLE_IMAGE -> {
                val binding = ItemPostSingleImageBinding.inflate(inflater, parent, false)
                SingleImagePostViewHolder(binding, onPostClick, onLikeClick)
            }

            VIEW_POST_IMAGE_GRID -> {
                val binding = ItemPostImageGridBinding.inflate(inflater, parent, false)
                ImageGridPostViewHolder(binding, onPostClick, onLikeClick, onImageClick)
            }

            else -> throw IllegalArgumentException("Unknown viewType type $viewType")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        Log.d(TAG, "full bind: ${getItem(position)?.id}")
        val post = getItem(position) ?: return

        when (holder) {
            is TextPostViewHolder -> holder.bind(post)
            is SingleImagePostViewHolder -> holder.bind(post)
            is ImageGridPostViewHolder -> holder.bind(post)
            else -> throw IllegalArgumentException(
                "Unknown ViewHolder: ${holder::class.java.simpleName}"
            )
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: List<Any?>
    ) {

        val likePayloads = payloads.filterIsInstance<PagingLikePayload>()

        if (
            likePayloads.isEmpty() ||
            likePayloads.size != payloads.size
        ) {
            onBindViewHolder(holder, position)
            return
        }

        // 获取最后一个LikePayload，因为可能点了很多次，只取最后一次结果
        val lastLikePayload = likePayloads.last()
        val post = getItem(position) ?: return
        Log.d(TAG, "like payload: ${post.id}")
        when (holder) {
            is TextPostViewHolder -> {
                holder.bindLike(lastLikePayload.isLiked, lastLikePayload.likeCount)
            }

            is SingleImagePostViewHolder -> holder.bindLike(
                lastLikePayload.isLiked,
                lastLikePayload.likeCount
            )

            is ImageGridPostViewHolder -> holder.bindLike(
                lastLikePayload.isLiked,
                lastLikePayload.likeCount
            )

            else -> onBindViewHolder(holder, position)
        }

    }


    // 根据 post 类型返回对应的 viewType
    override fun getItemViewType(position: Int): Int {
        val post = requireNotNull(getItem(position))

        return when (post.imageUrls.size) {
            0 -> VIEW_POST_TEXT
            1 -> VIEW_POST_SINGLE_IMAGE
            else -> VIEW_POST_IMAGE_GRID
        }
    }

    /**
     * 由于分三种，所以每一种都需要一个对应的 ViewHolder，一个用于文本，一个用于单张图片，一个用于多张图片网格
     * 单个ViewHolder对应一个列表的一个项
     * 每种布局有对应的 ViewHolder 类型；RecyclerView 只创建屏幕所需数量的 ViewHolder，并在不同数据之间复用
     */
    // region viewHolder
    private class TextPostViewHolder(
        private val binding: ItemPostTextBinding,
        private val onPostClick: (postId: Int) -> Unit,
        private val onLikeClick: (postId: Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private var boundPostId: Int? = null
        init {
            binding.likeButton.setOnClickListener {
                boundPostId?.let(onLikeClick)
            }
            binding.root.setOnClickListener {
                boundPostId?.let(onPostClick)
            }
        }

        fun bind(post: Post) {

            boundPostId = post.id

            Glide.with(binding.avatarImage)
                .load(post.author.avatarUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .circleCrop()
                .into(binding.avatarImage)

            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content

            bindLike(post.isLiked, post.likeCount)

        }

        fun bindLike(
            isLiked: Boolean,
            likeCount: Int
        ) {

            binding.likeCountText.text = likeCount.toString()

            binding.likeButton.setColorFilter(
                if (isLiked) {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_active)
                } else {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_inactive)
                }
            )

            binding.likeButton.alpha =
                if (isLiked) 1f else 0.5f
        }
    }

    private class SingleImagePostViewHolder(
        private val binding: ItemPostSingleImageBinding,
        private val onPostClick: (postId: Int) -> Unit,
        private val onLikeClick: (postId: Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private var boundPostId: Int? = null
        init {
            binding.likeButton.setOnClickListener {
                boundPostId?.let(onLikeClick)
            }
            binding.root.setOnClickListener {
                boundPostId?.let(onPostClick)
            }
        }

        fun bind(post: Post) {

            boundPostId = post.id
            Glide.with(binding.avatarImage)
                .load(post.author.avatarUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .circleCrop()
                .into(binding.avatarImage)

            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content

            // 之后使用 Glide 加载 post.imageUrls.first()
            Glide.with(binding.singlePostImage)
                .load(post.imageUrls.first())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .centerCrop()
                .into(binding.singlePostImage)

            bindLike(post.isLiked, post.likeCount)

        }

        fun bindLike(
            isLiked: Boolean,
            likeCount: Int
        ) {
            binding.likeCountText.text = likeCount.toString()

            binding.likeButton.setColorFilter(
                if (isLiked) {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_active)
                } else {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_inactive)
                }
            )

            binding.likeButton.alpha =
                if (isLiked) 1f else 0.5f
        }
    }

    private class ImageGridPostViewHolder(
        private val binding: ItemPostImageGridBinding,
        private val onPostClick: (postId: Int) -> Unit,
        private val onLikeClick: (postId: Int) -> Unit,
        private val onImageClick: (postId:Int, index: Int) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        private var boundPostId: Int? = null
        init {
            binding.likeButton.setOnClickListener {
                boundPostId?.let(onLikeClick)
            }
            binding.root.setOnClickListener {
                boundPostId?.let(onPostClick)
            }
            binding.postImageGrid.setOnImageClickListener { imageIndex ->
                boundPostId?.let { postId ->
                    onImageClick(postId, imageIndex)
                }
            }
        }

        fun bind(post: Post) {

            boundPostId = post.id
            Glide.with(binding.avatarImage)
                .load(post.author.avatarUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .circleCrop()
                .into(binding.avatarImage)

            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content

            binding.postImageGrid.setImageUrls(post.imageUrls)

            bindLike(post.isLiked, post.likeCount)

        }

        fun bindLike(
            isLiked: Boolean,
            likeCount: Int
        ) {
            binding.likeCountText.text = likeCount.toString()

            binding.likeButton.setColorFilter(
                if (isLiked) {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_active)
                } else {
                    ContextCompat.getColor(binding.root.context, R.color.post_like_inactive)
                }
            )

            binding.likeButton.alpha =
                if (isLiked) 1f else 0.5f
        }
    }
    // endregion

}
