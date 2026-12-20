package com.qjh.eyehelp.view

import android.content.Context
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.visionStandard.VisionDevelopmentStandard
import com.qjh.eyehelp.bean.visionStandard.MeanOfOcularAxisDevelopment
import com.qjh.eyehelp.bean.visionStandard.PhysiologicalDiopterDevelopmentStandard
import com.qjh.eyehelp.bean.visionStandard.VisionStandard

/**
 * 自定义表格
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class TableView(context: Context, attrs: AttributeSet) : FrameLayout(context, attrs) {

    private val mTable: TableLayout
    private var mColumnCount = 2  // 列数
    private var mRowCount = 2     // 行数

    init {
        LayoutInflater.from(context).inflate(R.layout.view_table, this)
        mTable = findViewById(R.id.tableView_table)
    }

    /**
     * 设置表格列数
     */
    fun setColumnNum(columnCount: Int) {
        mColumnCount = columnCount
    }

    /**
     * 设置表格行数
     */
    fun setRowNum(rowCount: Int) {
        mRowCount = rowCount
    }

    private fun newTableCell(text: String): TextView {
        val textView = TextView(context)
        textView.text = text
        textView.gravity = Gravity.CENTER
        textView.height = 100
        return textView
    }

    /**
     * 设置表格表头的值
     */
    fun setHeader(header: List<String>) {
        if (header.size == mColumnCount) {
            val tableRow = TableRow(context)
            for (value in header) {
                val tv = newTableCell(value)
                tv.setTextColor(ContextCompat.getColor(context, android.R.color.white))
                tableRow.addView(tv)
            }
            tableRow.setBackgroundColor(
                ContextCompat.getColor(
                    context,
                    R.color.colorDeepBlue
                )
            )
            mTable.addView(tableRow)
        }
    }

    /**
     * 添加一行
     */
    private fun addRows(value: VisionStandard, i: Int): TableRow {
        val tableRow = TableRow(context)
        tableRow.addView(newTableCell(value.age))
        when (value) {
            is VisionDevelopmentStandard -> {
                tableRow.addView(newTableCell(value.standard))
            }
            is PhysiologicalDiopterDevelopmentStandard -> {
                tableRow.addView(newTableCell(value.physiologicalDiopter))
            }
            is MeanOfOcularAxisDevelopment -> {
                tableRow.addView(newTableCell(value.annualGrowthMean))
                tableRow.addView(newTableCell(value.averageMean))
                tableRow.addView(newTableCell(value.standardMean))
                tableRow.addView(newTableCell(value.upperLimitMean))
            }
        }
        if (i % 2 == 0) {
            tableRow.setBackgroundColor(
                ContextCompat.getColor(
                    context,
                    R.color.colorVeryLightGray
                )
            )
        }
        return tableRow
    }

    fun addRows1(rowValues: ArrayList<VisionDevelopmentStandard>) {
        for (i in rowValues.indices) {
            mTable.addView(addRows(rowValues[i], i))
        }
    }

    fun addRows2(rowValues: ArrayList<PhysiologicalDiopterDevelopmentStandard>) {
        for (i in rowValues.indices) {
            mTable.addView(addRows(rowValues[i], i))
        }
    }

    fun addRows3(rowValues: ArrayList<MeanOfOcularAxisDevelopment>) {
        for (i in rowValues.indices) {
            mTable.addView(addRows(rowValues[i], i))
        }
    }

    /**
     * 添加通用数据行，每行单元格数量与表头一致
     */
    fun addRows(rows: List<List<String>>) {
        rows.forEachIndexed { i, values ->
            val tableRow = TableRow(context)
            values.forEach { tableRow.addView(newTableCell(it)) }
            if (i % 2 == 0) {
                tableRow.setBackgroundColor(
                    ContextCompat.getColor(
                        context,
                        R.color.colorVeryLightGray
                    )
                )
            }
            mTable.addView(tableRow)
        }
    }
}