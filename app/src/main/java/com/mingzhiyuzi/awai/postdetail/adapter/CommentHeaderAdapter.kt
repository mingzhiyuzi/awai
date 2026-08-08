package com.mingzhiyuzi.awai.postdetail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mingzhiyuzi.awai.R
import com.mingzhiyuzi.awai.databinding.ItemCommentHeaderBinding

/**
 * PostAdapter              → 动态内容
 * CommentHeaderAdapter     → 评论（3）
 * CommentAdapter           → 三条评论
 */
class CommentHeaderAdapter : RecyclerView.Adapter<CommentHeaderAdapter.CommentHeaderViewHolder>() {

    private var commentCount = 0

    fun updateCommentCount(count: Int) {
        commentCount = count
        // 只通知第0项item的view数据更新
        notifyItemChanged(0)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CommentHeaderViewHolder {
        val binding = ItemCommentHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CommentHeaderViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CommentHeaderViewHolder,
        position: Int
    ) {
        holder.bind(commentCount)
    }

    // 意思是告诉 RecyclerView：这个 Adapter 始终提供 1 个 item
    override fun getItemCount(): Int = 1

    class CommentHeaderViewHolder(private val binding: ItemCommentHeaderBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(commentCount: Int) {
            binding.commentHeaderText.text = binding.root.context.getString(R.string.comment_count, commentCount)
        }
    }



}