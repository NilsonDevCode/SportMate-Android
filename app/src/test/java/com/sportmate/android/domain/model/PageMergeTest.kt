package com.sportmate.android.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PageMergeTest {
    @Test
    fun latestDuplicateReplacesOldValueWithoutChangingListPosition() {
        val first = listOf("a" to 1, "b" to 1)
        val next = listOf("a" to 2, "c" to 1)
        assertEquals(listOf("a" to 2, "b" to 1, "c" to 1), first.mergeLatest(next) { it.first })
    }
}
