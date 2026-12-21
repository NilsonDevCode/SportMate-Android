package com.sportmate.android.domain.model

private const val NEXT_PAGE = 1L

data class NotificationPageBo(
    val content: List<NotificationBo>,
    val page: Int,
    val totalElements: Long,
    val unreadCount: Long,
) {
    fun hasMore(size: Int): Boolean = (page.toLong() + NEXT_PAGE) * size < totalElements
}
