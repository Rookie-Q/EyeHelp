package com.qjh.eyehelp.bean

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/**
 * User表
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
@Parcelize
data class User(
    var id: Int,
    var name: String,
    var age: Int,
    var sex: String,
    var phoneNumber: String,
    var password: String,
    var address: String,
    var createTime: String
) : Parcelable