package com.mingzhiyuzi.awai.main.discovery.data

import com.mingzhiyuzi.awai.main.discovery.model.DiscoveryTopic
import io.reactivex.Single
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

class FakeDiscoveryTopicRemoteDataSource : DiscoveryTopicRemoteDataSource {
    private val allTopics: List<DiscoveryTopic> =
        listOf(
            DiscoveryTopic(
                101L,
                "战国织田信长",
                "远端推荐：桶狭间之战与织田家的战国故事。",
                3280
            ),
            DiscoveryTopic(
                102L,
                "XG 音乐现场",
                "远端推荐：舞台直拍、巡演和新歌讨论。",
                4150
            ),
            DiscoveryTopic(
                103L,
                "小松菜奈电影",
                "远端推荐：电影镜头、角色与造型分享。",
                2760
            ),
            DiscoveryTopic(
                104L,
                "日系胶片摄影",
                "远端推荐：夏日光影与胶片色彩记录。",
                1890
            )
        )

    override fun searchTopics(keyword: String): Single<List<DiscoveryTopic>> {
        // 将所有英文字母转为小写，且使用区域无关（ROOT） 的规则

        val normalizedKeyword = keyword.trim { it <= ' ' }.lowercase(Locale.ROOT)

        if (normalizedKeyword.contains("远端代码错误")) {
            return Single.error(
                IllegalStateException("远端代码错误不回退缓存")
            )
        }

        if (normalizedKeyword.contains("断网") || normalizedKeyword.contains("强制失败")) {
            return Single.error(
                IOException("模拟网络连接失败")
            )
        }


        return Single.fromCallable {
            allTopics.filter { topic ->
                topic.title.lowercase(Locale.ROOT).contains(normalizedKeyword) ||
                        topic.description.lowercase(Locale.ROOT).contains(normalizedKeyword)
            }
        }.delay(600L, TimeUnit.MILLISECONDS)
    }
}
