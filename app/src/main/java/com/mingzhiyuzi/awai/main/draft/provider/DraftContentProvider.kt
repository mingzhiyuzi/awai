package com.mingzhiyuzi.awai.main.draft.provider

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri

class DraftContentProvider : ContentProvider() {

    private lateinit var databaseHelper: DraftDatabaseHelper

    companion object {
        private const val MATCH_POST_DRAFTS = 1
        private const val MATCH_POST_DRAFT = 2

        private val URI_MATCHER = UriMatcher(
            UriMatcher.NO_MATCH
        ).apply {

            /**
             * # 表示数字 ID，因此这两个 URI 的含义是：
             * content://.../post_drafts
             * → 草稿列表
             *
             * content://.../post_drafts/12
             * → ID 为 12 的单条草稿
             */
            addURI(
                DraftContract.AUTHORITY,
                DraftContract.PATH_POST_DRAFTS,
                MATCH_POST_DRAFTS
            )
            addURI(
                DraftContract.AUTHORITY,
                "${DraftContract.PATH_POST_DRAFTS}/#",
                MATCH_POST_DRAFT
            )

        }
    }

    override fun onCreate(): Boolean {

        val providerContext = context ?: return false

        databaseHelper = DraftDatabaseHelper(providerContext)

        return true

    }

    override fun getType(uri: Uri): String {
        return when(URI_MATCHER.match(uri)) {
            MATCH_POST_DRAFTS -> DraftContract.MIME_TYPE_POST_DRAFTS
            MATCH_POST_DRAFT -> DraftContract.MIME_TYPE_POST_DRAFT
            else -> throw IllegalArgumentException("不支持的草稿 URI：$uri")
        }
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String?>?
    ): Int {

        if(URI_MATCHER.match(uri) != MATCH_POST_DRAFT) {

            throw IllegalArgumentException(
                "不支持删除该 URI 的草稿：$uri"
            )

        }

        val draftId = uri.lastPathSegment
            ?: throw IllegalArgumentException(
                "不支持的草稿 URI：$uri"
            )

        val deleteCount = databaseHelper.writableDatabase.delete(
            DraftDatabaseHelper.TABLE_POST_DRAFTS,
            "${DraftContract.COLUMN_ID} = ?",
            arrayOf(draftId)
        )

        if(deleteCount > 0) {

            requireNotNull(context).contentResolver.notifyChange(
                DraftContract.POST_DRAFTS_URI,
                null
            )

        }

        return deleteCount

    }



    override fun insert(
        uri: Uri,
        values: ContentValues?
    ): Uri {

        if(URI_MATCHER.match(uri) != MATCH_POST_DRAFTS) {
            throw IllegalArgumentException(
                "不支持向该 URI 新增草稿：$uri"
            )
        }

        val draftId = databaseHelper.writableDatabase.insertOrThrow(
            DraftDatabaseHelper.TABLE_POST_DRAFTS,
            null,
            requireNotNull(values)
        )


        val insertedUri = ContentUris.withAppendedId(
            DraftContract.POST_DRAFTS_URI,
            draftId
        )

        requireNotNull(context).contentResolver.notifyChange(
            DraftContract.POST_DRAFTS_URI,
            null
        )

        return insertedUri

    }

    override fun query(
        uri: Uri,
        projection: Array<out String?>?,
        selection: String?,
        selectionArgs: Array<out String?>?,
        sortOrder: String?
    ): Cursor {
        return when(URI_MATCHER.match(uri)) {

            MATCH_POST_DRAFTS -> {
                databaseHelper.readableDatabase.query(
                    DraftDatabaseHelper.TABLE_POST_DRAFTS,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sortOrder ?: "${DraftContract.COLUMN_UPDATED_AT_MILLIS} DESC"
                )
            }

            MATCH_POST_DRAFT -> {
                val draftId = uri.lastPathSegment
                    ?: throw IllegalArgumentException(
                        "不支持的草稿 URI：$uri"
                    )
                databaseHelper.readableDatabase.query(
                    DraftDatabaseHelper.TABLE_POST_DRAFTS,
                    projection,
                    "${DraftContract.COLUMN_ID} = ?",
                    arrayOf(draftId),
                    null,
                    null,
                    null
                )
            }

            else -> throw IllegalArgumentException(
                "不支持的草稿 URI：$uri"
            )

        }
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String?>?
    ): Int {
        if(URI_MATCHER.match(uri) != MATCH_POST_DRAFT) {

            throw IllegalArgumentException(
                "不支持更新该 URI 的草稿：$uri"
            )

        }

        val draftId = uri.lastPathSegment
            ?: throw IllegalArgumentException(
                "草稿 URI 中缺少 ID：$uri"
            )

        val updatedCount = databaseHelper.writableDatabase.update(
            DraftDatabaseHelper.TABLE_POST_DRAFTS,
            requireNotNull(values),
            "${DraftContract.COLUMN_ID} = ?",
            arrayOf(draftId)
        )

        if (updatedCount > 0) {
            requireNotNull(context).contentResolver.notifyChange(
                DraftContract.POST_DRAFTS_URI,
                null
            )
        }

        return updatedCount
    }
}