package com.mingzhiyuzi.awai.main.discovery.di;



import com.mingzhiyuzi.awai.main.discovery.DiscoverySearchContract;
import com.mingzhiyuzi.awai.main.discovery.DiscoverySearchPresenter;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoverySearchRepository;
import com.mingzhiyuzi.awai.main.discovery.data.InMemoryDiscoverySearchRepository;

import dagger.Module;
import dagger.Provides;

@Module
public class DiscoverySearchModule {

    @DiscoveryScope
    @Provides
    public DiscoverySearchRepository provideDiscoverySearchRepository() {
        return new InMemoryDiscoverySearchRepository();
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
