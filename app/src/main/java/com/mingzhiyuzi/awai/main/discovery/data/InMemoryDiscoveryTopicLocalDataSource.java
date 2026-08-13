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

public class InMemoryDiscoveryTopicLocalDataSource implements DiscoveryTopicLocalDataSource {

    private final List<DiscoveryTopic> allTopics = Collections.unmodifiableList(
            Arrays.asList(new DiscoveryTopic(
                    1L,
                    "战国织田信长",
                    "讨论织田信长、桶狭间之战与战国时代的变革。",
                    1280
            ), new DiscoveryTopic(
                    2L,
                    "战国上杉谦信",
                    "越后之龙、川中岛之战，以及上杉家的战国故事。",
                    860
            ), new DiscoveryTopic(
                    3L,
                    "战国真田幸村",
                    "真田十勇士、大坂之阵与幸村相关讨论。",
                    730
            ), new DiscoveryTopic(
                    4L,
                    "XG 音乐现场",
                    "分享 XG 的舞台、音乐录影带与现场演出感受。",
                    2160
            ), new DiscoveryTopic(
                    5L,
                    "小松菜奈电影",
                    "讨论小松菜奈参演电影中的角色、镜头与造型。",
                    1540
            ), new DiscoveryTopic(
                    6L,
                    "日系胶片摄影",
                    "记录胶片相机、街头光影和带有呼吸感的日常画面。",
                    980
            ), new DiscoveryTopic(
                    7L,
                    "京都夏日散步",
                    "从鸭川到祇园，交换安静旅行与城市观察。",
                    640
            ),new DiscoveryTopic(
                    8L,
                    "断网时的本地话题缓存",
                    "网络暂不可用时，仍可展示上次缓存的话题内容。",
                    42
            ))
    );

    @Override
    public Single<List<DiscoveryTopic>> searchTopics(String keyword) {


        // 将所有英文字母转为小写，且使用区域无关（ROOT） 的规则
        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);

        if(normalizedKeyword.contains("强制失败")) {
            return Single.error(
                    new IllegalStateException("模拟本地缓存读取失败")
            );
        }

        /**
         * fromCallable 的含义是：先把搜索逻辑包装成一个 Single，此时它还没真正执行；
         * 之后由 Presenter 决定在哪个线程订阅、何时取消。
         */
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
        }).delay(
                normalizedKeyword.contains("战国") ? 3_500L : 300L,
                TimeUnit.MILLISECONDS
        );

    }
}
