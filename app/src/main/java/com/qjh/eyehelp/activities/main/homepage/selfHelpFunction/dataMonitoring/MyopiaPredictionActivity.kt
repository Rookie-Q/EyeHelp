package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.MyopiaPredictionConditionAdapter
import com.qjh.eyehelp.bean.MyopiaPredictionCondition
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.MyopiaPredictionRepository
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 近视预测Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MyopiaPredictionActivity : BaseActivity() {

    private lateinit var mTbvMyopiaPrediction: TitleBackView
    private lateinit var mCtvMyopiaPrediction: CardTitleView
    private lateinit var mRvMyopiaPrediction: RecyclerView
    private lateinit var mBtnForecast: Button
    private lateinit var mProBar: ProgressBar
    private val myopiaPredictionConditionList = ArrayList<MyopiaPredictionCondition>()
    private val myopiaPredictionRepository = MyopiaPredictionRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_myopia_prediction)

        // mTbvMyopiaPrediction
        mTbvMyopiaPrediction = findViewById(R.id.tbv_myopiaPrediction)
        mTbvMyopiaPrediction.setTitle(getString(R.string.txt_myopiaPrediction)) // 设置标题为“近视预测”

        // mCtvMyopiaPrediction
        mCtvMyopiaPrediction = findViewById(R.id.ctv_myopiaPrediction)
        mCtvMyopiaPrediction.setTitle(getString(R.string.txt_relevantInfo))

        // mRvMyopiaPrediction
        mRvMyopiaPrediction = findViewById(R.id.rv_myopiaPrediction)
        // 添加Android自带的分割线
        mRvMyopiaPrediction.addItemDecoration(
            DividerItemDecoration(
                this, DividerItemDecoration.VERTICAL
            )
        )
        initMyopiaPredictionConditions() // 初始化
        val layoutManager = LinearLayoutManager(this)
        mRvMyopiaPrediction.layoutManager = layoutManager
        val adapter = MyopiaPredictionConditionAdapter(this, myopiaPredictionConditionList)
        mRvMyopiaPrediction.adapter = adapter

        // mBtnForecast, mProBar
        mBtnForecast = findViewById(R.id.btn_forecast)
        mProBar = findViewById(R.id.proBar_myopiaPrediction)
        mBtnForecast.setOnClickListener {
            val selection = adapter.selection() ?: return@setOnClickListener
            // 预测由服务端计算，图表曲线与结论文案均来自接口
            mBtnForecast.isEnabled = false
            mProBar.visibility = View.VISIBLE
            lifecycleScope.launch {
                try {
                    val prediction = myopiaPredictionRepository.predict(
                        selection.initialAge,
                        selection.initialDegree,
                        selection.intervention,
                        selection.habitLevel,
                    )
                    mProBar.visibility = View.GONE
                    mBtnForecast.isEnabled = true
                    startActivity(
                        MyopiaPredictionResultActivity.createIntent(
                            this@MyopiaPredictionActivity, prediction
                        )
                    )
                } catch (e: ApiException) {
                    mProBar.visibility = View.GONE
                    mBtnForecast.isEnabled = true
                    ToastUtils.showShortCenter(
                        this@MyopiaPredictionActivity,
                        e.message ?: getString(R.string.txt_feedbackSubmit_failed)
                    )
                }
            }
        }
    }

    private fun initMyopiaPredictionConditions() {
        val selectStr = getString(R.string.txt_select)
        myopiaPredictionConditionList.add(
            MyopiaPredictionCondition(
                getString(R.string.txt_initialMyopiaAge),
                selectStr
            )
        )
        myopiaPredictionConditionList.add(
            MyopiaPredictionCondition(
                getString(R.string.txt_initialMyopiaDegree),
                selectStr
            )
        )
        myopiaPredictionConditionList.add(
            MyopiaPredictionCondition(
                getString(R.string.txt_myopicInterventionMeasure),
                selectStr
            )
        )
        myopiaPredictionConditionList.add(
            MyopiaPredictionCondition(
                getString(R.string.txt_eyeBehaviorHabits),
                selectStr
            )
        )
    }
}
