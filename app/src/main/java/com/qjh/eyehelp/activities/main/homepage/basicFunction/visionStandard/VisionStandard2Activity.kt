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
 * 儿童眼轴发育标准均值表Activity
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionStandard2Activity : BaseActivity() {

    private lateinit var mTbv: TitleBackView
    private lateinit var mTtv: TableTitleView
    private lateinit var mTable: TableView
    private val contentRepository = ContentRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vision_standard2)

        // mTbv
        mTbv = findViewById(R.id.tbv_visionStandard2)
        mTbv.setTitle(getString(R.string.txt_visionStandard)) // 设置标题为“视力标准”

        // mTtv
        mTtv = findViewById(R.id.ttv_visionStandard2)
        mTtv.setNumber(1)
        mTtv.setTitle(getString(R.string.txt_visionStandard_3))

        mTable = findViewById(R.id.table_meanOfOcularAxisDevelopment)
        loadTable()
    }

    /**
     * 表格数据由服务端维护，按 code 取用。
     */
    private fun loadTable() {
        lifecycleScope.launch {
            try {
                val table = contentRepository.visionStandardTables()
                    .firstOrNull { it.code == CODE_OCULAR_AXIS }
                renderTable(table)
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@VisionStandard2Activity,
                    e.message ?: getString(R.string.txt_visionStandard)
                )
            }
        }
    }

    private fun renderTable(table: VisionStandardTableDto?) {
        if (table == null || table.headers.isEmpty()) {
            return
        }
        mTable.apply {
            setColumnNum(table.headers.size)
            setRowNum(table.rows.size)
            setHeader(table.headers)
            addRows(table.rows)
        }
    }

    private companion object {
        const val CODE_OCULAR_AXIS = "OCULAR_AXIS"
    }
}
