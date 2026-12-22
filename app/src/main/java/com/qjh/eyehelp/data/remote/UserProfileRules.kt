package com.qjh.eyehelp.data.remote

/** 性别取值，与服务端 Sex 枚举一一对应 */
object UserSex {
    const val MALE = "MALE"
    const val FEMALE = "FEMALE"
}

/** 注册与个人信息共用的字段规则，取值与服务端校验保持一致 */
object ProfileRules {
    /** 年龄可选范围 */
    val AGE_RANGE = 1..120

    /** 姓名长度上限 */
    const val NAME_MAX_LENGTH = 20
}
