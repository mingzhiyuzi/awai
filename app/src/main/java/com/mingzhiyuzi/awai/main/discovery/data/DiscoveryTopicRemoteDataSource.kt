package com.mingzhiyuzi.awai.main.discovery.data

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic
import io.reactivex.Single

interface DiscoveryTopicRemoteDataSource {
    fun searchTopics(keyword: String): Single<List<DiscoveryTopic>>
}
