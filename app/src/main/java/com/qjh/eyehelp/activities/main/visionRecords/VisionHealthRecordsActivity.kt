package com.qjh.eyehelp.activities.main.visionRecords

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.VisionRecordAdapter
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.VisionRecordRepository
import com.qjh.eyehelp.databinding.ActivityVisionHealthRecordsBinding
import com.qjh.eyehelp.utils.ToastUtils
import kotlinx.coroutines.launch

class VisionHealthRecordsActivity : BaseActivity() {

    private lateinit var binding: ActivityVisionHealthRecordsBinding
    private val adapter = VisionRecordAdapter()
    private val visionRecordRepository = VisionRecordRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVisionHealthRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 设置Title为“视力健康档案”
        binding.titleView.setTitle(getString(R.string.txt_visionHealthRecords))

        binding.rvVisionRecords.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
        binding.rvVisionRecords.layoutManager = LinearLayoutManager(this)
        binding.rvVisionRecords.adapter = adapter

        loadRecords()
    }

    /**
     * 视力记录来自服务端 /vision-records，按测量时间倒序展示。
     */
    private fun loadRecords() {
        lifecycleScope.launch {
            try {
                val records = visionRecordRepository.listAll()
                adapter.submit(records)
                binding.tvNoVisionRecords.visibility =
                    if (records.isEmpty()) View.VISIBLE else View.GONE
                binding.rvVisionRecords.visibility =
                    if (records.isEmpty()) View.GONE else View.VISIBLE
            } catch (e: ApiException) {
                binding.rvVisionRecords.visibility = View.GONE
                binding.tvNoVisionRecords.visibility = View.VISIBLE
                ToastUtils.showShortCenter(
                    this@VisionHealthRecordsActivity,
                    e.message ?: getString(R.string.txt_visionRecordsEmpty)
                )
            }
        }
    }
}
