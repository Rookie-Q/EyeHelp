package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.MyopiaPredictionDto
import com.qjh.eyehelp.ui.screen.prediction.MyopiaPredictionResultScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme

/**
 * 近视预测结果Activity：页面已迁移到 Compose（MyopiaPredictionResultScreen），
 * 预测结果由服务端返回，通过 Intent 额外项传入。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class MyopiaPredictionResultActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ages = intent.getIntArrayExtra(EXTRA_AGES)
        val baselineSeries = intent.getIntArrayExtra(EXTRA_BASELINE_SERIES)
        val predictedSeries = intent.getIntArrayExtra(EXTRA_PREDICTED_SERIES)
        if (!intent.hasExtra(EXTRA_INITIAL_AGE) || ages == null || baselineSeries == null || predictedSeries == null) {
            finish() // 缺少服务端预测结果，直接退出
            return
        }
        val initialAge = intent.getIntExtra(EXTRA_INITIAL_AGE, 0)
        val initialDegree = intent.getIntExtra(EXTRA_INITIAL_DEGREE, 0)
        val nextYearDegree = intent.getIntExtra(EXTRA_NEXT_YEAR_DEGREE, 0)
        val degreeAt18 = intent.getIntExtra(EXTRA_DEGREE_AT_18, 0)

        setContent {
            EyeHelpTheme {
                MyopiaPredictionResultScreen(
                    initialAge = initialAge,
                    initialDegree = initialDegree,
                    nextYearDegree = nextYearDegree,
                    degreeAt18 = degreeAt18,
                    ages = ages.toList(),
                    baselineSeries = baselineSeries.toList(),
                    predictedSeries = predictedSeries.toList(),
                    onBack = ::finish,
                )
            }
        }
    }

    companion object {
        private const val EXTRA_INITIAL_AGE = "initialAge"
        private const val EXTRA_INITIAL_DEGREE = "initialDegree"
        private const val EXTRA_NEXT_YEAR_DEGREE = "nextYearDegree"
        private const val EXTRA_DEGREE_AT_18 = "degreeAt18"
        private const val EXTRA_AGES = "ages"
        private const val EXTRA_BASELINE_SERIES = "baselineSeries"
        private const val EXTRA_PREDICTED_SERIES = "predictedSeries"

        fun createIntent(context: Context, prediction: MyopiaPredictionDto): Intent =
            Intent(context, MyopiaPredictionResultActivity::class.java).apply {
                putExtra(EXTRA_INITIAL_AGE, prediction.initialAge)
                putExtra(EXTRA_INITIAL_DEGREE, prediction.initialDegree)
                putExtra(EXTRA_NEXT_YEAR_DEGREE, prediction.predictedDegreeNextYear)
                putExtra(EXTRA_DEGREE_AT_18, prediction.predictedDegreeAt18)
                putExtra(EXTRA_AGES, prediction.ages.toIntArray())
                putExtra(EXTRA_BASELINE_SERIES, prediction.baselineSeries.toIntArray())
                putExtra(EXTRA_PREDICTED_SERIES, prediction.predictedSeries.toIntArray())
            }
    }
}
