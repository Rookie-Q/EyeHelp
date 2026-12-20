package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.ContentRepository
import com.qjh.eyehelp.data.remote.VisionStandardTableDto
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TableTitleView
import com.qjh.eyehelp.view.TableView
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch

/**
 * 学龄前婴幼儿视力发育标准Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionStandard1Activity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mTtv1: TableTitleView
    private lateinit var mTtv2: TableTitleView
    private lateinit var mTable1: TableView
    private lateinit var mTable2: TableView
    private val contentRepository = ContentRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vision_standard1)

        // mTbv
        mTbv = findViewById(R.id.tbv_visionStandard1)
        mTbv.setTitle(getString(R.string.txt_visionStandard)) // 设置标题为“视力标准”

        // mTtv1
        mTtv1 = findViewById(R.id.ttv_visionStandard1_1)
        mTtv1.setNumber(1)
        mTtv1.setTitle(getString(R.string.txt_visionStandard_1))

        // mTtv2
        mTtv2 = findViewById(R.id.ttv_visionStandard1_2)
        mTtv2.setNumber(2)
        mTtv2.setTitle(getString(R.string.txt_visionStandard_2))

        mTable1 = findViewById(R.id.table_visionDevelopmentStandard)
        mTable2 = findViewById(R.id.table_physiologicalDiopterDevelopmentStandard)
        loadTables()
    }

    /**
     * 表格数据由服务端维护，按 code 分别填充两张表。
     */
    private fun loadTables() {
        lifecycleScope.launch {
            try {
                val tables = contentRepository.visionStandardTables().associateBy { it.code }
                renderTable(tables[CODE_VISION_DEVELOPMENT], mTable1)
                renderTable(tables[CODE_PHYSIOLOGICAL_DIOPTER], mTable2)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@VisionStandard1Activity,
                    e.message ?: getString(R.string.txt_visionStandard)
                )
            }
        }
    }

    private fun renderTable(table: VisionStandardTableDto?, tableView: TableView) {
        if (table == null || table.headers.isEmpty()) {
            return
        }
        tableView.apply {
            setColumnNum(table.headers.size)
            setRowNum(table.rows.size)
            setHeader(table.headers)
            addRows(table.rows)
        }
    }

    private companion object {
        const val CODE_VISION_DEVELOPMENT = "VISION_DEVELOPMENT"
        const val CODE_PHYSIOLOGICAL_DIOPTER = "PHYSIOLOGICAL_DIOPTER"
    }
}
