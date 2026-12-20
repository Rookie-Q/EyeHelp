package com.qjh.eyehelp.server.common

/**
 * 资源不存在或不属于当前用户。
 */
class NotFoundException(message: String) : RuntimeException(message)
