package com.qjh.eyehelp.data.remote

/**
 * 近视预测：提交条件由服务端计算并查询最近一次结果。
 */
class MyopiaPredictionRepository(
    private val api: EyeHelpApi = ApiClient.api,
) {

    suspend fun predict(
        initialAge: Int,
        initialDegree: Int,
        intervention: String,
        habitLevel: String,
    ): MyopiaPredictionDto = apiCall {
        api.predictMyopia(
            MyopiaPredictionBody(initialAge, initialDegree, intervention, habitLevel),
        )
    }

    suspend fun latest(): MyopiaPredictionStatusDto =
        apiCall { api.latestMyopiaPrediction() }
}
