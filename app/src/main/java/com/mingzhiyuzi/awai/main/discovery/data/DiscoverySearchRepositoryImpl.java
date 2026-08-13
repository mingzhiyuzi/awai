package com.mingzhiyuzi.awai.main.discovery.data;

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;

import java.io.IOException;
import java.util.List;

import io.reactivex.Single;

public class DiscoverySearchRepositoryImpl implements DiscoverySearchRepository {

    private final DiscoveryTopicRemoteDataSource remoteDataSource;
    private final DiscoveryTopicLocalDataSource localDataSource;

    public DiscoverySearchRepositoryImpl(
            DiscoveryTopicRemoteDataSource remoteDataSource,
            DiscoveryTopicLocalDataSource localDataSource
    ) {
        this.remoteDataSource = remoteDataSource;
        this.localDataSource = localDataSource;
    }

    @Override
    public Single<List<DiscoveryTopic>> searchTopics(String keyword) {
        return remoteDataSource.searchTopics(keyword).onErrorResumeNext(
                throwable -> {
                    if(throwable instanceof IOException) {
                        return localDataSource.searchTopics(keyword);
                    }
                    return Single.error(throwable);
                }
        );
    }
}
