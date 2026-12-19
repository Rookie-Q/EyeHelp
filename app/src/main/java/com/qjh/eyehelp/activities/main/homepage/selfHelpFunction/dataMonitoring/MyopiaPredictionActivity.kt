package com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.MyopiaPredictionConditionAdapter
import com.qjh.eyehelp.bean.MyopiaPredictionCondition
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView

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
            if (adapter.isAllItemsSelected()) {
                mProBar.visibility = View.VISIBLE
                Handler(Looper.getMainLooper()).postDelayed({
                    mProBar.visibility = View.GONE
                    val intent = Intent(this, MyopiaPredictionResultActivity::class.java)
                    startActivity(intent) // 预测
                }, 1500)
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