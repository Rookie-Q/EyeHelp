package com.qjh.eyehelp.server.user

import com.qjh.eyehelp.server.common.NotFoundException
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID

/**
 * 头像存储配置，目录可通过 eyehelp.storage.avatar-dir 覆盖。
 */
@ConfigurationProperties("eyehelp.storage")
class StorageProperties {
    var avatarDir: String = "./data/avatars"
}

/**
 * 头像文件落盘与读取，文件名只允许服务端生成的形式，避免路径穿越。
 */
@Component
class AvatarStorage(
    private val properties: StorageProperties,
) {

    /**
     * 保存上传的头像，返回客户端可访问的相对地址。
     */
    fun store(userId: Long, file: MultipartFile): String {
        val extension = ALLOWED_TYPES[file.contentType?.lowercase()]
            ?: throw IllegalArgumentException("仅支持 JPG 或 PNG 格式的图片")
        if (file.size > MAX_BYTES) {
            throw IllegalArgumentException("头像大小不能超过 2MB")
        }
        val filename = "$userId-${UUID.randomUUID()}.$extension"
        val directory = rootDirectory()
        Files.createDirectories(directory)
        file.inputStream.use { input ->
            Files.copy(input, directory.resolve(filename), StandardCopyOption.REPLACE_EXISTING)
        }
        return "$PUBLIC_PREFIX/$filename"
    }

    /**
     * 解析文件名对应的磁盘文件，不存在时按 404 处理。
     */
    fun load(filename: String): Path {
        if (!FILENAME_PATTERN.matches(filename)) {
            throw NotFoundException("头像不存在")
        }
        val directory = rootDirectory()
        val path = directory.resolve(filename).normalize()
        if (!path.startsWith(directory) || !Files.isRegularFile(path)) {
            throw NotFoundException("头像不存在")
        }
        return path
    }

    private fun rootDirectory(): Path =
        Paths.get(properties.avatarDir).toAbsolutePath().normalize()

    private companion object {
        const val PUBLIC_PREFIX = "/api/v1/files/avatars"
        const val MAX_BYTES = 2L * 1024 * 1024
        val ALLOWED_TYPES = mapOf("image/jpeg" to "jpg", "image/png" to "png")
        val FILENAME_PATTERN = Regex("""^\d+-[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\.(jpg|png)$""")
    }
}
