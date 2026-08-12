package com.mingzhiyuzi.awai.main.discovery;

import java.util.List;

public interface DiscoverySearchContract {

    interface View {

        void showInitial();

        void showLoading();

        void showSearchResults(
                List<DiscoveryTopic> topics
        );

        void showEmpty();

        void showSearchError(
                String message
        );

    }

    interface Presenter {

        void search(String keyword);

        void onDestroy();

    }

}
