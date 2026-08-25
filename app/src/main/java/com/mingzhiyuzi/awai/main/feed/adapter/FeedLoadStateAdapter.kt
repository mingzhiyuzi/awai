package com.mingzhiyuzi.awai.main.feed.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mingzhiyuzi.awai.databinding.ItemFeedLoadStateBinding

class FeedLoadStateAdapter(
    private val retry: () -> Unit
) : LoadStateAdapter<FeedLoadStateAdapter.LoadStateViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        loadState: LoadState
    ): LoadStateViewHolder {
        val binding = ItemFeedLoadStateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return LoadStateViewHolder(
            binding = binding,
            retry = retry
        )
    }

    override fun onBindViewHolder(
        holder: LoadStateViewHolder,
        loadState: LoadState
    ) {
        holder.bind(loadState)
    }

    class LoadStateViewHolder(
        private val binding: ItemFeedLoadStateBinding,
        retry: () -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.loadMoreRetryButton.setOnClickListener {
                retry()
            }
        }

        fun bind(loadState: LoadState) {
            val isLoading = loadState is LoadState.Loading
            val isError = loadState is LoadState.Error

            binding.loadMoreProgress.isVisible = isLoading
            binding.loadMoreErrorText.isVisible = isError
            binding.loadMoreRetryButton.isVisible = isError
        }
    }
}