package com.mingzhiyuzi.awai.main.feed.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class PostTypeConvertersTest {

    private val converters = PostTypeConverters()


    @Test
    fun imageUrls_roundTrip_returnsOriginalList() {
        val originalImageUrls = listOf(
            "https://example.com/post-1.jpg",
            "https://example.com/小松菜奈.jpg"
        )

        val json = converters.imageUrlsToJson(
            originalImageUrls
        )

        val restoredImageUrls = converters.jsonToImageUrls(
            json
        )

        assertEquals(
            originalImageUrls,
            restoredImageUrls
        )


    }

    @Test
    fun emptyImageUrls_roundTrip_returnsEmptyList() {
        val json = converters.imageUrlsToJson(
            emptyList()
        )

        val restoredImageUrls = converters.jsonToImageUrls(
            json
        )

        assertEquals(
            emptyList<String>(),
            restoredImageUrls
        )
    }

    @Test
    fun invalidJson_returnsEmptyList() {
        val imageUrls = converters.jsonToImageUrls(
            "{ this is not valid json }"
        )

        assertEquals(
            emptyList<String>(),
            imageUrls
        )
    }

}