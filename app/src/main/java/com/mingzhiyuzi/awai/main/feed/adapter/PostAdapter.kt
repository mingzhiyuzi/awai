package com.mingzhiyuzi.awai.main.feed.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ItemPostImageGridBinding
import com.mingzhiyuzi.awai.databinding.ItemPostSingleImageBinding
import com.mingzhiyuzi.awai.databinding.ItemPostTextBinding
import com.mingzhiyuzi.awai.main.feed.formatter.PostTimeFormatter
import com.mingzhiyuzi.awai.model.Post

class PostAdapter(
    private val posts: List<Post>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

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
        Log.d(
            TAG,
            "onCreateViewHolder: viewType=$viewType"
        )
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_POST_TEXT -> {
                val binding = ItemPostTextBinding.inflate(inflater, parent, false)
                TextPostViewHolder(binding)
            }

            VIEW_POST_SINGLE_IMAGE -> {
                val binding = ItemPostSingleImageBinding.inflate(inflater, parent, false)
                SingleImagePostViewHolder(binding)
            }

            VIEW_POST_IMAGE_GRID -> {
                val binding = ItemPostImageGridBinding.inflate(inflater, parent, false)
                ImageGridPostViewHolder(binding)
            }

            else -> throw IllegalArgumentException("Unknown viewType type $viewType")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val post = posts[position]
        Log.d(
            TAG,
            "onBindViewHolder: position=$position, " +
                    "postId=${post.id}, " +
                    "holder=${System.identityHashCode(holder)}"
        )
        when (holder) {
            is TextPostViewHolder -> holder.bind(post)
            is SingleImagePostViewHolder -> holder.bind(post)
            is ImageGridPostViewHolder -> holder.bind(post)
            else -> throw IllegalArgumentException(
                "Unknown ViewHolder: ${holder::class.java.simpleName}"
            )
        }
    }

    override fun getItemCount(): Int {
        return posts.size
    }

    // 根据 post 类型返回对应的 viewType
    override fun getItemViewType(position: Int): Int {
        val post = posts[position]
        return when (post.imageUrls.size) {
            0 -> VIEW_POST_TEXT
            1 -> VIEW_POST_SINGLE_IMAGE
            else -> VIEW_POST_IMAGE_GRID
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        Log.d(
            TAG,
            "onViewRecycled: " +
                    "holder=${System.identityHashCode(holder)}, " +
                    "type=${holder.itemViewType}"
        )
    }

    /**
     * 由于分三种，所以每一种都需要一个对应的 ViewHolder，一个用于文本，一个用于单张图片，一个用于多张图片网格
     * 单个ViewHolder对应一个列表的一个项
     * 每种布局有对应的 ViewHolder 类型；RecyclerView 只创建屏幕所需数量的 ViewHolder，并在不同数据之间复用
     */
    // region viewHolder
    private class TextPostViewHolder(
        private val binding: ItemPostTextBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content
            binding.likeCountText.text = post.likeCount.toString()
        }
    }

    private class SingleImagePostViewHolder(
        private val binding: ItemPostSingleImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content
            binding.likeCountText.text = post.likeCount.toString()

            // 之后使用 Glide 加载 post.imageUrls.first()
            binding.singlePostImage.setImageResource(R.mipmap.ic_launcher)
        }
    }

    private class ImageGridPostViewHolder(
        private val binding: ItemPostImageGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.authorNameText.text = post.author.displayName
            binding.createdAtText.text = PostTimeFormatter.format(post.createdAtMillis)
            binding.postContentText.text = post.content
            binding.likeCountText.text = post.likeCount.toString()
            // 后面实现九宫格时绑定 post.imageUrls
        }
    }
    // endregion

}