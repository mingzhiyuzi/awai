package com.mingzhiyuzi.awai.main.discovery.di;

import com.mingzhiyuzi.awai.main.discovery.DiscoverySearchContract;
import com.mingzhiyuzi.awai.main.discovery.data.DiscoverySearchRepository;

import dagger.BindsInstance;
import dagger.Component;

/**
 * Repository：Dagger 知道怎么创建（Module 的 @Provides）
 * View：Fragment 是 Android 创建的，Dagger 不应也不能 new
 * Factory + @BindsInstance：创建对象图时把“当前 Fragment”交给 Dagger
 * Presenter：Dagger 结合当前 View + Repository 创建
 */
@DiscoveryScope
@Component(modules = DiscoverySearchModule.class)
public interface DiscoverySearchComponent {

    DiscoverySearchRepository repository();

    DiscoverySearchContract.Presenter presenter();

    /**
     * 创建 DiscoverySearchComponent 时，
     * 请外部必须提供一个 DiscoverySearchContract.View；
     * Dagger 把这个已存在的 view 保存进对象图。
     */
    @Component.Factory
    interface Factory {

        DiscoverySearchComponent create(
                @BindsInstance DiscoverySearchContract.View view
        );

    }

}
