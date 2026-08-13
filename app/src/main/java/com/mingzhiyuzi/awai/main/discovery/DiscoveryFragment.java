package com.mingzhiyuzi.awai.main.discovery;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.mingzhiyuzi.awai.R;
import com.mingzhiyuzi.awai.databinding.FragmentDiscoveryBinding;
import com.mingzhiyuzi.awai.main.discovery.adapter.DiscoveryTopicAdapter;
import com.mingzhiyuzi.awai.main.discovery.di.DaggerDiscoverySearchComponent;
import com.mingzhiyuzi.awai.main.discovery.di.DiscoverySearchComponent;
import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.subjects.PublishSubject;

public class DiscoveryFragment extends Fragment implements DiscoverySearchContract.View {

    private FragmentDiscoveryBinding binding;

    @Nullable
    private DiscoverySearchContract.Presenter presenter;

    @Nullable
    private DiscoveryTopicAdapter topicAdapter;

    private final PublishSubject<String> keywordSubject = PublishSubject.create();

    private final CompositeDisposable viewDisposables =
            new CompositeDisposable();

    // 点击“搜索”按钮时提交的关键词
    @Nullable
    private String imeSubmittedKeyword;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DataBindingUtil.inflate(
                inflater,
                R.layout.fragment_discovery,
                container,
                false
        );
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.setLifecycleOwner(getViewLifecycleOwner());
        binding.setPageTitle(getString(R.string.discovery));

        showInitial();

        DiscoverySearchComponent component = DaggerDiscoverySearchComponent.factory().create(this);

        presenter = component.presenter();

        setupListeners();
        observeKeywordChanges();
        setupRecyclerView();
    }

    @Override
    public void onDestroyView() {
        viewDisposables.clear();
        if(presenter != null) {
            presenter.onDestroy();
            presenter = null;
        }
        binding.discoveryRecyclerView.setAdapter(null);
        topicAdapter = null;
        binding = null;
        super.onDestroyView();
    }

    // region MVP中的view方法
    @Override
    public void showInitial() {
        hideAllContentStates();
        binding.initHintText.setVisibility(View.VISIBLE);
    }

    @Override
    public void showLoading() {
        hideAllContentStates();
        binding.loadingProgress.setVisibility(View.VISIBLE);
    }

    @Override
    public void showSearchResults(List<DiscoveryTopic> topics) {

        if(topicAdapter == null) {
            return;
        }

        topicAdapter.submitList(topics);

        hideAllContentStates();
        binding.discoveryRecyclerView.setVisibility(View.VISIBLE);

    }

    @Override
    public void showEmpty() {
        hideAllContentStates();
        binding.searchEmptyText.setVisibility(View.VISIBLE);
    }

    @Override
    public void showSearchError(String message) {
        hideAllContentStates();
        binding.searchErrorText.setVisibility(View.VISIBLE);
        if (message == null || message.isEmpty()) {
            binding.searchErrorText.setText(R.string.discovery_search_error);
        } else {
            binding.searchErrorText.setText(message);
        }
    }

    // endregion

    // region 工具方法
    private void hideAllContentStates() {
        binding.loadingProgress.setVisibility(View.GONE);
        binding.initHintText.setVisibility(View.GONE);
        binding.searchEmptyText.setVisibility(View.GONE);
        binding.searchErrorText.setVisibility(View.GONE);
        binding.discoveryRecyclerView.setVisibility(View.GONE);
    }
    // endregion

    // region listeners
    private void setupListeners() {
        binding.searchTopicEditText.setOnEditorActionListener(
                (textView, actionId, keyEvent) -> {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH
                            && presenter != null) {
                        Editable editable = binding.searchTopicEditText.getText();

                        String keyword = editable == null
                                ? ""
                                : editable.toString();

                        imeSubmittedKeyword = keyword.trim();

                        presenter.search(imeSubmittedKeyword);

                        return true;
                    }
                    return false;
                }
        );

        binding.searchTopicEditText.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void afterTextChanged(Editable editable) {
                        String keyword = editable == null
                                ? ""
                                : editable.toString();

                        Log.d("DiscoverySearch", "输入关键词：" + keyword);

                        keywordSubject.onNext(keyword);
                    }

                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

                    }

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {

                    }
                }

        );

    }
    // endregion

    // region observe
    private void observeKeywordChanges() {

        Disposable keywordDisposable = keywordSubject
                .map(String::trim)
                .distinctUntilChanged()
                /**
                 * 最新一次输入后，连续等 1 秒没有新的输入
                 * → 才搜索这个最新关键词。
                 */
                .debounce(1000L, TimeUnit.MILLISECONDS)
                // observeOn(main) 的意思是：在这行代码之后，所有操作都切换到主线程（Android UI 线程）执行。
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        keyword -> {
                            Log.d(
                                    "DiscoverySearch",
                                    "RxJava 收到关键词：" + keyword
                            );

                            if (keyword.equals(imeSubmittedKeyword)) {
                                imeSubmittedKeyword = null;
                                return;
                            }

                            if(presenter != null) {
                                presenter.search(keyword);
                            }
                        },
                        throwable -> Log.e(
                                "DiscoverySearch",
                                "关键词输入流异常",
                                throwable
                        )
                );

        viewDisposables.add(keywordDisposable);

    }
    // endregion

    // region recyclerView
    private void setupRecyclerView() {
        topicAdapter = new DiscoveryTopicAdapter();
        binding.discoveryRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.discoveryRecyclerView.setAdapter(topicAdapter);
    }
    // endregion
}
