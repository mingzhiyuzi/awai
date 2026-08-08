package com.mingzhiyuzi.awai.main.feed.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [PostEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(PostTypeConverters::class)
abstract class AwaiDatabase : RoomDatabase() {

    abstract fun postDao(): PostDao

}