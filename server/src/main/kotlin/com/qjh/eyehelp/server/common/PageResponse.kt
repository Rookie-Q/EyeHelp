package com.qjh.eyehelp.server.common

import org.springframework.data.domain.Page

data class PageResponse<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val total: Long,
) {
    companion object {
        fun <S : Any, T> from(page: Page<S>, mapper: (S) -> T): PageResponse<T> =
            PageResponse(
                items = page.content.map(mapper),
                page = page.number,
                size = page.size,
                total = page.totalElements,
            )
    }
}
