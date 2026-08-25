package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 *
 * Int          → SQLite INTEGER，直接支持
 * String       → SQLite TEXT，直接支持
 * List<String> → SQLite 不支持，需要自定义转换器
 *
 * PostEntity.imageUrls
 * 类型是 List<String>
 *         ↓
 * 在 AwaiDatabase 已注册转换器中寻找
 *         ↓
 * 找到 List<String> ↔ String
 *         ↓
 * 数据库使用 TEXT 保存
 *
 * 是根据字段类型自动选择转换器的，不需要手动指定。
 */
class PostTypeConverters {

    private val gson = Gson()

    private val imageUrlsType =
        object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun imageUrlsToJson(imageUrls: List<String>): String {
        return gson.toJson(imageUrls)
    }

    @TypeConverter
    fun jsonToImageUrls(json: String): List<String> {
        return runCatching {
            gson.fromJson<List<String>>(
                json,
                imageUrlsType
            )
        }.getOrNull().orEmpty()
    }
}