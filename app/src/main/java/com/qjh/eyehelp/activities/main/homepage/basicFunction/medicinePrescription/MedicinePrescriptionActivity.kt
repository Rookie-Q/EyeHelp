package com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.adapter.PrescriptionAdapter
import com.qjh.eyehelp.bean.Prescription
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.HealthAssessmentRepository
import com.qjh.eyehelp.data.remote.PrescriptionDto
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.CardTitleView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 中药配伍Activity（对接服务端 /content/prescriptions）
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
    private val contentRepository = ContentRepository()
    private val healthAssessmentRepository = HealthAssessmentRepository()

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

        mRvRecommended = findViewById(R.id.rv_recommendedPrescription)
        mRvRecommended.layoutManager = LinearLayoutManager(this)
        mRvOthers = findViewById(R.id.rv_otherPrescription)
        mRvOthers.layoutManager = LinearLayoutManager(this)

        loadPrescriptions()
        checkSelfAssessment()
    }    /**
     * 服务端按 id 顺序返回配伍，前 5 条作为推荐，其余作为其他配伍。
     */
    private fun loadPrescriptions() {
        lifecycleScope.launch {
            try {
                val prescriptions = contentRepository.prescriptions()
                recommendPrescriptionList.clear()
                recommendPrescriptionList.addAll(prescriptions.take(5).map { it.toLocal() })
                otherPrescriptionList.clear()
                otherPrescriptionList.addAll(prescriptions.drop(5).map { it.toLocal() })
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@MedicinePrescriptionActivity,
                    e.message ?: getString(R.string.title_medicinePrescription)
                )
            }
            mRvRecommended.adapter = PrescriptionAdapter(recommendPrescriptionList, this@MedicinePrescriptionActivity)
            mRvOthers.adapter = PrescriptionAdapter(otherPrescriptionList, this@MedicinePrescriptionActivity)
        }
    }

    private fun PrescriptionDto.toLocal(): Prescription =
        Prescription(
            id = id,
            name = name,
            function = function,
            component = component,
            usage = usage,
            dosage = dosage.orEmpty(),
            fitPeople = fitPeople.orEmpty(),
            note = note.orEmpty(),
            createTime = "",
        )

    /**
     * 自评等级以服务端最近一次结果为准。
     */
    private fun checkSelfAssessment() {
        lifecycleScope.launch {
            val status = try {
                healthAssessmentRepository.latest()
            } catch (_: ApiException) {
                null
            }
            if (status?.assessed == true) {
                showAssessedDialog(status.level.orEmpty())
            } else {
                showNotAssessedDialog()
            }
        }
    }

    private fun showAssessedDialog(level: String) {
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.txt_tips))
            setMessage("您当前的视力影响因素等级为：$level，是否更改？")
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
    }

    private fun showNotAssessedDialog() {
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
