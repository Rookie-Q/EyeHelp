package com.qjh.eyehelp.server.user

import org.springframework.core.io.Resource
import org.springframework.core.io.UrlResource
import org.springframework.http.CacheControl
import org.springframework.http.MediaType
import org.springframework.http.MediaTypeFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Duration

/**
 * 头像文件读取接口，公开访问且只允许服务端生成的文件名。
 */
@RestController
@RequestMapping("/api/v1/files")
class AvatarFileController(
    private val avatarStorage: AvatarStorage,
) {

    @GetMapping("/avatars/{filename}")
    fun avatar(@PathVariable filename: String): ResponseEntity<Resource> {
        val path = avatarStorage.load(filename)
        val mediaType = MediaTypeFactory.getMediaType(filename)
            .orElse(MediaType.APPLICATION_OCTET_STREAM)
        return ResponseEntity.ok()
            .contentType(mediaType)
            .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
            .body(UrlResource(path.toUri()))
    }
}
