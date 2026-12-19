package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.os.Bundle
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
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
        showLineChart()

        // mTvExplanationAge, mTvExplanationDegree, mTvExplanationNextAge, mTvExplanationAge17
        val myApplication = applicationContext as MyApplication
        val values = myApplication.getConditionValues()
        mTvExplanationAge = findViewById(R.id.tv_explanation_age)
        mTvExplanationAge.text = values[MyApplication.INITIAL_MYOPIA_AGE]
        mTvExplanationDegree = findViewById(R.id.tv_explanation_degree)
        mTvExplanationDegree.text = values[MyApplication.INITIAL_MYOPIA_DEGREE]
        mTvExplanationNextAge = findViewById(R.id.tv_explanation_nextAge)
        mTvExplanationNextAge.text = "315"
        mTvExplanationAge17 = findViewById(R.id.tv_explanation_age17)
        mTvExplanationAge17.text = "965"
    }

    private fun showLineChart() {
        val axisXLabel = "(周岁)"
        val axisXValues = ArrayList<String>()
        for (i in 6..17) {
            axisXValues.add(i.toString())
        }

        // 近视度数
        val axisYLabel = "(度)"
        val axisYValuesNoIntervene = ArrayList<Float>(
            listOf(300F, 315F, 335F, 405F, 495F, 580F, 640F, 675F, 755F, 820F, 930F, 965F)
        )
        val axisYValuesIntervene = ArrayList<Float>(
            listOf(300F, 305F, 305F, 370F, 445F, 495F, 510F, 515F, 520F, 530F, 535F, 545F)
        )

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
}