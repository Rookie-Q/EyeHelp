package com.qjh.eyehelp.server.user

import com.qjh.eyehelp.server.domain.user.User

data class UserProfile(
    val id: Long,
    val phone: String,
    val name: String?,
    val age: Int?,
    val sex: String?,
    val avatarUrl: String?,
    val unitIds: List<Long>,
    val roles: List<String>,
)

fun User.toProfile(): UserProfile =
    UserProfile(
        id = requireNotNull(id),
        phone = phone,
        name = name,
        age = age?.toInt(),
        sex = sex?.name,
        avatarUrl = avatarUrl,
        unitIds = unitIds.toList(),
        roles = listOf("USER"),
    )
