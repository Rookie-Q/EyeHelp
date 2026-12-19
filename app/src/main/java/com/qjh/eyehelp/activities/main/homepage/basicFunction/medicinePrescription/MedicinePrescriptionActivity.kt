package com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.adapter.PrescriptionAdapter
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.Prescription
import com.qjh.eyehelp.db.MySQLiteOpenHelper
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView

/**
 * 中药配伍Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MedicinePrescriptionActivity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mCtvRecommended: CardTitleView
    private lateinit var mCtvOthers: CardTitleView
    private lateinit var mRvRecommended: RecyclerView
    private lateinit var mRvOthers: RecyclerView

    private val recommendPrescriptionList = ArrayList<Prescription>()
    private val otherPrescriptionList = ArrayList<Prescription>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medicine_prescription)

        // mTbv
        mTbv = findViewById(R.id.tbv_medicinePrescription)
        mTbv.setTitle(getString(R.string.title_medicinePrescription)) // 设置标题为“中药配伍”

        // mCtvRecommended
        mCtvRecommended = findViewById(R.id.ctv_medicinePrescription_recommended)
        mCtvRecommended.setTitle(getString(R.string.txt_recommendedPrescription))

        // mCtvOthers
        mCtvOthers = findViewById(R.id.ctv_medicinePrescription_others)
        mCtvOthers.setTitle(getString(R.string.txt_otherPrescription))

        val dbHelper = MySQLiteOpenHelper(
            this, getString(R.string.app_database_name),
            resources.getInteger(R.integer.app_database_version)
        )
        val db = dbHelper.writableDatabase
        val allPrescriptionList = dbHelper.getAllPrescription(db)

        // mRvRecommended
        initRecommendPrescription(allPrescriptionList) // 初始化处方数据
        val recommendedPrescriptionLayoutManager = LinearLayoutManager(this)
        mRvRecommended = findViewById(R.id.rv_recommendedPrescription)
        mRvRecommended.layoutManager = recommendedPrescriptionLayoutManager
        val recommendedPrescriptionAdapter =
            PrescriptionAdapter(
                recommendPrescriptionList,
                this,
                MyApplication.PRESCRIPTION_TYPE_RECOMMENDED
            )
        mRvRecommended.adapter = recommendedPrescriptionAdapter

        // mRvOthers
        initOtherPrescription(allPrescriptionList) // 初始化处方数据
        val otherPrescriptionLayoutManager = LinearLayoutManager(this)
        mRvOthers = findViewById(R.id.rv_otherPrescription)
        mRvOthers.layoutManager = otherPrescriptionLayoutManager
        val otherPrescriptionAdapter =
            PrescriptionAdapter(otherPrescriptionList, this, MyApplication.PRESCRIPTION_TYPE_OTHERS)
        mRvOthers.adapter = otherPrescriptionAdapter

        val myApplication = applicationContext as MyApplication
        if (myApplication.getTestState(this)) {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_tips))
                setMessage("您当前的视力影响因素等级为：${myApplication.getTestLevel(this@MedicinePrescriptionActivity)}，是否更改？")
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_yes)) { _, _ ->
                    val intent = Intent(
                        this@MedicinePrescriptionActivity,
                        HealthSelfAssessmentActivity::class.java
                    )
                    startActivity(intent)
                    finish()
                }
                setNegativeButton(getString(R.string.txt_no)) { _, _ -> }
                show()
            }
        } else {
            AlertDialog.Builder(this).apply {
                setTitle(getString(R.string.txt_tips))
                setMessage("请先完成健康自评")
                setCancelable(false)
                setPositiveButton(getString(R.string.txt_ok)) { _, _ ->
                    val intent = Intent(
                        this@MedicinePrescriptionActivity,
                        HealthSelfAssessmentActivity::class.java
                    )
                    startActivity(intent)
                    finish() // 退出当前页面
                }
                setNegativeButton(getString(R.string.txt_close)) { _, _ ->
                    finish() // 退出当前页面
                }
                show()
            }
        }
    }

    private fun initRecommendPrescription(allPrescriptionList: ArrayList<Prescription>) {
        recommendPrescriptionList.add(allPrescriptionList[0])
        recommendPrescriptionList.add(allPrescriptionList[1])
        recommendPrescriptionList.add(allPrescriptionList[2])
        recommendPrescriptionList.add(allPrescriptionList[3])
        recommendPrescriptionList.add(allPrescriptionList[4])
    }

    private fun initOtherPrescription(allPrescriptionList: ArrayList<Prescription>) {
        otherPrescriptionList.add(allPrescriptionList[5])
        otherPrescriptionList.add(allPrescriptionList[6])
    }
}