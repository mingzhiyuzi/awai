package com.mingzhiyuzi.awai.main.discovery;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mingzhiyuzi.awai.main.discovery.data.DiscoverySearchRepository;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;

/**
 * 这是 MVP 中真正协调 View 与 Repository 的类
 */
public class DiscoverySearchPresenter implements DiscoverySearchContract.Presenter{

    @Nullable
    private DiscoverySearchContract.View view;

    @NonNull
    private final DiscoverySearchRepository repository;

    private final CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Nullable
    private Disposable currentSearchDisposable;

    public DiscoverySearchPresenter(
            @NonNull DiscoverySearchContract.View view,
            @NonNull DiscoverySearchRepository repository
    ) {
        this.view = view;
        this.repository = repository;
    }

    @Override
    public void search(String keyword) {

        Log.d(
                "DiscoverySearch",
                "真正发起搜索：keyword=" + keyword
        );

        if(view == null) {
            return;
        }

        String normalizedKeyword = keyword == null
                ? ""
                : keyword.trim();

        // 取消上一笔搜索
        cancelCurrentSearch();

        if (normalizedKeyword.isEmpty()) {
            view.showInitial();
            return;
        }

        view.showLoading();


        // 搜索在 IO 线程执行，结果回到主线程更新 View。
        currentSearchDisposable = repository.searchTopics(normalizedKeyword)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        topics -> {

                            if(view == null) {
                                return;
                            }

                            if(topics.isEmpty()) {
                                view.showEmpty();
                            }else {
                                view.showSearchResults(topics);
                            }
                        },
                        e -> {
                            if(view != null) {
                                view.showSearchError(e.getMessage());
                            }
                        }
                );


        compositeDisposable.add(currentSearchDisposable);

    }

    private void cancelCurrentSearch() {
        // remove() 会把它从容器移除，并自动 dispose()。
        if (currentSearchDisposable != null) {
            compositeDisposable.remove(currentSearchDisposable);
            currentSearchDisposable = null;
        }
    }

    @Override
    public void onDestroy() {
        currentSearchDisposable = null;
        compositeDisposable.clear();
        view = null;
    }
}
