package com.mingzhiyuzi.awai.main.feed.formatter

import android.text.format.DateUtils

object PostTimeFormatter {

    fun format(createdAtMillis: Long): CharSequence {
        return DateUtils.getRelativeTimeSpanString(
            createdAtMillis,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        )
    }

}