package com.mingzhiyuzi.awai.postdetail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ItemCommentBinding
import com.mingzhiyuzi.awai.main.feed.formatter.PostTimeFormatter
import com.mingzhiyuzi.awai.model.Comment

private val COMMENT_DIFF_CALLBACK = object : DiffUtil.ItemCallback<Comment>() {
    override fun areItemsTheSame(
        oldItem: Comment,
        newItem: Comment
    ): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(
        oldItem: Comment,
        newItem: Comment
    ): Boolean {
        return oldItem == newItem
    }


}

class CommentAdapter(
    private val onCommentClick: (comment: Comment) -> Unit
): ListAdapter<Comment, CommentAdapter.CommentViewHolder>(COMMENT_DIFF_CALLBACK) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CommentViewHolder {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CommentViewHolder,
        position: Int
    ) {
        val comment = getItem(position)
        holder.bind(comment)

        holder.itemView.setOnClickListener {
            onCommentClick(comment)
        }

    }

    class CommentViewHolder(private val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(comment: Comment) {


            Glide.with(binding.commentAvatarImage)
                .load(comment.author.avatarUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .circleCrop()
                .into(binding.commentAvatarImage)

            binding.commentNameTextView.text =
                comment.author.displayName

            binding.commentContentTextView.text = comment.replyToUserName?.let { replyToUserName ->
                binding.root.context.getString(R.string.comment_reply_content, replyToUserName, comment.content)
            } ?: comment.content

            binding.commentTimeTextView.text = PostTimeFormatter.format(comment.createdAtMillis)

        }
    }

}