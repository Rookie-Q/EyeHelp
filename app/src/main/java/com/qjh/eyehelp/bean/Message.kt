package com.qjh.eyehelp.bean

/**
 * Message表
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
data class Message(
    val id: Int,
    val type: String,
    val title: String,
    val content: String,
    var state: String,
    val senderId: Int,
    val receiverId: Int,
    val image: ByteArray,
    val sendTime: String,
    val remoteId: Long = 0) {    // 服务端消息 id，本地旧数据为 0
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Message

        if (!image.contentEquals(other.image)) return false

        return true
    }

    override fun hashCode(): Int {
        return image.contentHashCode()
    }
}