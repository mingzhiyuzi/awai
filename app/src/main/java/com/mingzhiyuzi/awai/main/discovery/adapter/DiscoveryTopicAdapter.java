package com.mingzhiyuzi.awai.main.discovery.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.mingzhiyuzi.awai.databinding.ItemDiscoveryTopicBinding;
import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;


class DiscoveryTopicDiffCallback extends DiffUtil.ItemCallback<DiscoveryTopic> {
    @Override
    public boolean areItemsTheSame(@NonNull DiscoveryTopic oldItem, @NonNull DiscoveryTopic newItem) {
        // 判断是否是同一个对象，通常用唯一ID
        return oldItem.getId() == newItem.getId();
    }

    @Override
    public boolean areContentsTheSame(@NonNull DiscoveryTopic oldItem, @NonNull DiscoveryTopic newItem) {
        // 判断内容是否变化，用于决定是否需要重新绘制
        return oldItem.getTitle().equals(newItem.getTitle())
                && oldItem.getDescription().equals(newItem.getDescription())
                && oldItem.getPostCount() == newItem.getPostCount();
    }
}


public class DiscoveryTopicAdapter extends ListAdapter<DiscoveryTopic, DiscoveryTopicAdapter.TopicViewHolder> {


    public DiscoveryTopicAdapter() {
        super(new DiscoveryTopicDiffCallback());
    }

    @NonNull
    @Override
    public TopicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDiscoveryTopicBinding binding = ItemDiscoveryTopicBinding
                .inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TopicViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TopicViewHolder holder, int position) {
        DiscoveryTopic topic = getItem(position);

        holder.bind(topic);

    }

    static class TopicViewHolder extends RecyclerView.ViewHolder {

        private final ItemDiscoveryTopicBinding binding;

        public TopicViewHolder(@NonNull ItemDiscoveryTopicBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(DiscoveryTopic topic) {
            binding.setTopic(topic);
            binding.executePendingBindings();
        }

    }

}
