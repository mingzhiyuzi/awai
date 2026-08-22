package com.mingzhiyuzi.awai.main.draft.provider

import android.net.Uri

object DraftContract {

    const val AUTHORITY =
        "com.mingzhiyuzi.awai.draftprovider"

    const val PATH_POST_DRAFTS = "post_drafts"

    val POST_DRAFTS_URI: Uri =
        Uri.parse("content://$AUTHORITY/$PATH_POST_DRAFTS")

    const val COLUMN_ID = "_id"
    const val COLUMN_CONTENT = "content"
    const val COLUMN_UPDATED_AT_MILLIS = "updated_at_millis"

    const val MIME_TYPE_POST_DRAFTS =
        "vnd.android.cursor.dir/vnd.$AUTHORITY.$PATH_POST_DRAFTS"

    const val MIME_TYPE_POST_DRAFT =
        "vnd.android.cursor.item/vnd.$AUTHORITY.$PATH_POST_DRAFTS"

}