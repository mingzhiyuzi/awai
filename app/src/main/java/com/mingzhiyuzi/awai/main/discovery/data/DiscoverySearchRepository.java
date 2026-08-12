package com.mingzhiyuzi.awai.main.discovery.data;

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;

import java.util.List;

import io.reactivex.Single;

public interface DiscoverySearchRepository {

    /**
     * Single<T> 是 RxJava 2 中的一种“异步结果容器”。
     * 它表达的承诺很简单：
     * 未来只会给你一个成功结果
     * 或给你一个错误
     * 它不会像 Observable 那样连续发很多次数据。
     * 例如搜索：
     * Single<List<DiscoveryTopic>> searchTopics(String keyword)
     * 含义是：
     * 这次搜索将来会：
     * - 成功一次，得到一个 List<DiscoveryTopic>
     * - 或失败一次，得到 Throwable
     * @param keyword
     * @return
     */
    Single<List<DiscoveryTopic>> searchTopics(String keyword);

}
