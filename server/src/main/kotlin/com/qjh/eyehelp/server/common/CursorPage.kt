package com.qjh.eyehelp.server.common

import java.time.Instant

/**
 * 键集分页结果：nextCursor 为 null 表示没有更多数据。
 */
data class CursorPage<T>(
    val items: List<T>,
    val nextCursor: String? = null,
)

/**
 * 游标定位：`<epochMillis>:<id>`。
 * 列表按时间倒序排列，同一毫秒内再用 id 倒序兜底，避免翻页重复或遗漏。
 */
data class CursorPosition(
    val epochMillis: Long,
    val id: Long,
) {
    val time: Instant get() = Instant.ofEpochMilli(epochMillis)

    /** 同一毫秒区间的开区间上界。 */
    val exclusiveUpper: Instant get() = time.plusMillis(1)

    companion object {
        fun parse(raw: String): CursorPosition {
            val parts = raw.split(':', limit = 2)
            val millis = parts.getOrNull(0)?.toLongOrNull()
            val id = parts.getOrNull(1)?.toLongOrNull()
            if (parts.size != 2 || millis == null || id == null) {
                throw IllegalArgumentException("cursor 格式不正确")
            }
            return CursorPosition(epochMillis = millis, id = id)
        }
    }
}

/**
 * 将多取一条的记录裁剪为当前页，并计算下一页游标。
 */
fun <T> buildCursorPage(
    fetched: List<T>,
    limit: Int,
    cursorOf: (T) -> String,
): CursorPage<T> {
    val hasMore = fetched.size > limit
    val items = if (hasMore) fetched.take(limit) else fetched
    return CursorPage(
        items = items,
        nextCursor = if (hasMore) cursorOf(items.last()) else null,
    )
}

fun encodeCursor(time: Instant, id: Long): String = "${time.toEpochMilli()}:$id"
