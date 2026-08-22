package com.mingzhiyuzi.awai.main.draft.provider

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DraftDatabaseHelper(
    context: Context
): SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    override fun onCreate(database: SQLiteDatabase) {
        database.execSQL(
            """
            CREATE TABLE $TABLE_POST_DRAFTS (
                ${DraftContract.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${DraftContract.COLUMN_CONTENT} TEXT NOT NULL,
                ${DraftContract.COLUMN_UPDATED_AT_MILLIS} INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        database: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // 当前只有第 1 版表结构，后续发生真实表结构变化时再迁移。
    }

    companion object {
        const val DATABASE_NAME = "awai_drafts.db"
        const val DATABASE_VERSION = 1
        const val TABLE_POST_DRAFTS = "post_drafts"
    }


}
