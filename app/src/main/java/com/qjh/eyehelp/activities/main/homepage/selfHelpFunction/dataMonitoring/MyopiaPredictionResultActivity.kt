package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.MyopiaPredictionDto
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import com.qjh.eyehelp.view.chart.MyLineChart
import lecho.lib.hellocharts.view.LineChartView

/**
 * 近视预测结果Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MyopiaPredictionResultActivity : BaseActivity() {

    private lateinit var mTbvMyopiaPredictionResult: TitleBackView
    private lateinit var mCtvMyopiaPredictionResult: CardTitleView
    private lateinit var mTvExplanationAge: TextView
    private lateinit var mTvExplanationDegree: TextView
    private lateinit var mTvExplanationNextAge: TextView
    private lateinit var mTvExplanationAge17: TextView
    private lateinit var mLineChart: LineChartView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ages = intent.getIntArrayExtra(EXTRA_AGES)
        val baselineSeries = intent.getIntArrayExtra(EXTRA_BASELINE_SERIES)
        val predictedSeries = intent.getIntArrayExtra(EXTRA_PREDICTED_SERIES)
        if (!intent.hasExtra(EXTRA_INITIAL_AGE) || ages == null || baselineSeries == null || predictedSeries == null) {
            finish() // 缺少服务端预测结果，直接退出
            return
        }
        setContentView(R.layout.activity_myopia_prediction_result)

        // mTbvMyopiaPredictionResult
        mTbvMyopiaPredictionResult = findViewById(R.id.tbv_myopiaPredictionResult)
        mTbvMyopiaPredictionResult.setTitle(getString(R.string.txt_myopiaPrediction)) // 设置标题为“近视预测”

        // mCtvMyopiaPredictionResult
        mCtvMyopiaPredictionResult = findViewById(R.id.ctv_myopiaPredictionResult)
        mCtvMyopiaPredictionResult.setTitle(getString(R.string.txt_explanation))
        mCtvMyopiaPredictionResult.setTextColor(getColor(android.R.color.black))
        mCtvMyopiaPredictionResult.setUnderlineColor(getColor(R.color.colorDeepBlue))

        mLineChart = findViewById(R.id.lineChart)
        showLineChart(ages, baselineSeries, predictedSeries)

        // mTvExplanationAge, mTvExplanationDegree, mTvExplanationNextAge, mTvExplanationAge17
        mTvExplanationAge = findViewById(R.id.tv_explanation_age)
        mTvExplanationAge.text =
            "${intent.getIntExtra(EXTRA_INITIAL_AGE, 0)}${getString(R.string.txt_ageSuffix)}"
        mTvExplanationDegree = findViewById(R.id.tv_explanation_degree)
        mTvExplanationDegree.text =
            "${intent.getIntExtra(EXTRA_INITIAL_DEGREE, 0)}${getString(R.string.txt_degree)}"
        mTvExplanationNextAge = findViewById(R.id.tv_explanation_nextAge)
        mTvExplanationNextAge.text = intent.getIntExtra(EXTRA_NEXT_YEAR_DEGREE, 0).toString()
        mTvExplanationAge17 = findViewById(R.id.tv_explanation_age17)
        mTvExplanationAge17.text = intent.getIntExtra(EXTRA_DEGREE_AT_18, 0).toString()
    }

    private fun showLineChart(ages: IntArray, baselineSeries: IntArray, predictedSeries: IntArray) {
        val axisXLabel = "(周岁)"
        val axisXValues = ArrayList<String>()
        for (age in ages) {
            axisXValues.add(age.toString())
        }

        // 近视度数：红线为无干预基准，蓝线为干预后预测
        val axisYLabel = "(度)"
        val axisYValuesNoIntervene = ArrayList<Float>(baselineSeries.map { it.toFloat() })
        val axisYValuesIntervene = ArrayList<Float>(predictedSeries.map { it.toFloat() })

        val myLineChart = MyLineChart()
        myLineChart.setDecimalDigitsNumber(0)
        myLineChart.setLineColorString("#F04937", "#458DFB")
        myLineChart.init(
            mLineChart,
            axisXLabel,
            axisXValues,
            axisYLabel,
            axisYValuesNoIntervene,
            axisYValuesIntervene
        )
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
