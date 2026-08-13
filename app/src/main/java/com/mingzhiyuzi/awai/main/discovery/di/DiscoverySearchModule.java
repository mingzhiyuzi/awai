package com.mingzhiyuzi.awai.main.discovery.di;



import com.mingzhiyuzi.awai.main.discovery.DiscoverySearchContract;
import com.mingzhiyuzi.awai.main.discovery.DiscoverySearchPresenter;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoverySearchRepository;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoverySearchRepositoryImpl;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoveryTopicLocalDataSource;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoveryTopicRemoteDataSource;
import com.mingzhiyuzi.awai.main.discovery.data.FakeDiscoveryTopicRemoteDataSource;
import com.mingzhiyuzi.awai.main.discovery.data.InMemoryDiscoveryTopicLocalDataSource;

import dagger.Module;
import dagger.Provides;

@Module
public class DiscoverySearchModule {

    @DiscoveryScope
    @Provides
    public DiscoveryTopicRemoteDataSource provideDiscoveryTopicRemoteDataSource() {
        return new FakeDiscoveryTopicRemoteDataSource();
    }

    @DiscoveryScope
    @Provides
    public DiscoveryTopicLocalDataSource provideDiscoveryTopicLocalDataSource() {
        return new InMemoryDiscoveryTopicLocalDataSource();
    }

    @DiscoveryScope
    @Provides
    public DiscoverySearchRepository provideDiscoverySearchRepository(
            DiscoveryTopicRemoteDataSource remoteDataSource,
            DiscoveryTopicLocalDataSource localDataSource
    ) {
        return new DiscoverySearchRepositoryImpl(remoteDataSource, localDataSource);
    }

    @DiscoveryScope
    @Provides
    public DiscoverySearchContract.Presenter provideDiscoverySearchPresenter(
        DiscoverySearchContract.View view,
        DiscoverySearchRepository repository
    ) {
        return new DiscoverySearchPresenter(view, repository);
    }


}
