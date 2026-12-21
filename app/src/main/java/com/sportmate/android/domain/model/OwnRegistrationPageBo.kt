package com.sportmate.android.domain.model

private const val NEXT_PAGE_INCREMENT = 1

data class OwnRegistrationPageBo(
    val items: List<EventRegistrationBo>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Long,
) {
    val hasMore: Boolean
        get() = page < totalPages - NEXT_PAGE_INCREMENT
}
