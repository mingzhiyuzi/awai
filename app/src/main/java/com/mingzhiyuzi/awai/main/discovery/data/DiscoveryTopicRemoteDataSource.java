package com.mingzhiyuzi.awai.main.discovery.data;

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;

import java.util.List;

import io.reactivex.Single;

public interface DiscoveryTopicRemoteDataSource {

    Single<List<DiscoveryTopic>> searchTopics(String keyword);

}
