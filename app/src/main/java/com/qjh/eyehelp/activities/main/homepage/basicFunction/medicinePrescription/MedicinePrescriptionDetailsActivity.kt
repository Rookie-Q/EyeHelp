package com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription

import android.os.Bundle
import android.widget.TextView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView


class MedicinePrescriptionDetailsActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mCtvFunction: CardTitleView
    private lateinit var mCtvComponent: CardTitleView
    private lateinit var mCtvUsage: CardTitleView
    private lateinit var mTvFunction: TextView
    private lateinit var mTvComponent: TextView
    private lateinit var mTvUsage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medicine_prescription_details)

        // mTbv
        mTbv = findViewById(R.id.tbv_prescriptionDetails)
        val prescriptionName = intent.getStringExtra("prescription_name")
        mTbv.setTitle(prescriptionName ?: "配伍名称") // 设置标题为“配伍名称”

        // mCtvFunction
        mCtvFunction = findViewById(R.id.ctv_prescription_function)
        mCtvFunction.setTitle(getString(R.string.txt_prescription_function))
        mCtvFunction.setTextBold(true)
        mCtvFunction.setVerticalBarMarginStart(30f)

        // mCtvComponent
        mCtvComponent = findViewById(R.id.ctv_prescription_component)
        mCtvComponent.setTitle(getString(R.string.txt_prescription_component))
        mCtvComponent.setTextBold(true)
        mCtvComponent.setVerticalBarMarginStart(30f)

        // mCtvUsage
        mCtvUsage = findViewById(R.id.ctv_prescription_usage)
        mCtvUsage.setTitle(getString(R.string.txt_prescription_usage))
        mCtvUsage.setTextBold(true)
        mCtvUsage.setVerticalBarMarginStart(30f)

        // mTvFunction
        mTvFunction = findViewById(R.id.tv_prescription_function)
        mTvFunction.text = getFormattedStr(intent.getStringExtra("prescription_function"))

        // mTvComponent
        mTvComponent = findViewById(R.id.tv_prescription_component)
        mTvComponent.text = getFormattedStr(intent.getStringExtra("prescription_component"))

        // mTvUsage
        mTvUsage = findViewById(R.id.tv_prescription_usage)
        mTvUsage.text = getFormattedStr(intent.getStringExtra("prescription_usage"))
    }

    private fun getFormattedStr(str: String?) = "\u3000\u3000" + str
}