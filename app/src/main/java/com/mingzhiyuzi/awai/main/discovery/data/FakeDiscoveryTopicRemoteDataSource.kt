package com.mingzhiyuzi.awai.main.discovery.data;

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import io.reactivex.Single;

public class FakeDiscoveryTopicRemoteDataSource implements DiscoveryTopicRemoteDataSource {

    private final List<DiscoveryTopic> allTopics = Collections.unmodifiableList(
            Arrays.asList(
                    new DiscoveryTopic(
                            101L,
                            "战国织田信长",
                            "远端推荐：桶狭间之战与织田家的战国故事。",
                            3280
                    ),
                    new DiscoveryTopic(
                            102L,
                            "XG 音乐现场",
                            "远端推荐：舞台直拍、巡演和新歌讨论。",
                            4150
                    ),
                    new DiscoveryTopic(
                            103L,
                            "小松菜奈电影",
                            "远端推荐：电影镜头、角色与造型分享。",
                            2760
                    ),
                    new DiscoveryTopic(
                            104L,
                            "日系胶片摄影",
                            "远端推荐：夏日光影与胶片色彩记录。",
                            1890
                    )
            )
    );

    @Override
    public Single<List<DiscoveryTopic>> searchTopics(String keyword) {

        // 将所有英文字母转为小写，且使用区域无关（ROOT） 的规则
        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);

        if (normalizedKeyword.contains("远端代码错误")) {
            return Single.error(
                    new IllegalStateException("远端代码错误不回退缓存")
            );
        }

        if(normalizedKeyword.contains("断网") || normalizedKeyword.contains("强制失败")) {
            return Single.error(
                    new IOException("模拟网络连接失败")
            );
        }


        return Single.fromCallable(() -> {
            List<DiscoveryTopic> matchedTopics = new ArrayList<>();

            for (DiscoveryTopic topic : allTopics) {

                String title = topic.getTitle().toLowerCase(Locale.ROOT);
                String description = topic.getDescription().toLowerCase(Locale.ROOT);

                if (title.contains(normalizedKeyword) || description.contains(normalizedKeyword)) {
                    matchedTopics.add(topic);
                }

            }

            return matchedTopics;
        }).delay(600, TimeUnit.MILLISECONDS);

    }
}
