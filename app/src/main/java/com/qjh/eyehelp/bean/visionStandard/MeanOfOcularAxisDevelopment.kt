package com.qjh.eyehelp.bean.visionStandard

/**
 * 儿童眼轴发育均值
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MeanOfOcularAxisDevelopment(
    age: String,
    val annualGrowthMean: String,  // 年增长均值
    val averageMean: String,        // 平均均值
    val standardMean: String,       // 标准均值
    val upperLimitMean: String      // 上限均值
) : VisionStandard(age)