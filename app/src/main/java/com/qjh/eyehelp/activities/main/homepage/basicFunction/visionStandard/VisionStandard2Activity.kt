package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.visionStandard.MeanOfOcularAxisDevelopment
import com.qjh.eyehelp.view.TableTitleView
import com.qjh.eyehelp.view.TableView
import com.qjh.eyehelp.view.TitleBackView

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

        // region mTable
        val header = listOf("年龄", "年增长均值", "平均均值", "标准均值", "上限均值")
        val rowsValue = ArrayList<MeanOfOcularAxisDevelopment>()
        rowsValue.apply {
            add(MeanOfOcularAxisDevelopment("1周岁内", "0.6mm", "9mm", "16.2mm", "无数据"))
            add(MeanOfOcularAxisDevelopment("1-2周岁", "0.6mm", "10.5mm", "17.7mm", "无数据"))
            add(MeanOfOcularAxisDevelopment("3-4周岁", "0.5mm", "11.5mm", "18.7mm", "20.5mm"))
            add(MeanOfOcularAxisDevelopment("5-6周岁", "0.4mm", "12.4mm", "19.6mm", "21.1mm"))
            add(MeanOfOcularAxisDevelopment("7-8周岁", "0.4mm", "13.1mm", "20.3mm", "21.5mm"))
            add(MeanOfOcularAxisDevelopment("9-10周岁", "0.4mm", "13.9mm", "21.1mm", "22.0mm"))
            add(
                MeanOfOcularAxisDevelopment(
                    "满11周岁", "0.3-0.4mm", "14.3mm", "21.6mm", "22.4mm"
                )
            )
            add(
                MeanOfOcularAxisDevelopment(
                    "满12周岁", "0.3-0.4mm", "14.6mm", "22.0mm", "22.6mm"
                )
            )
            add(MeanOfOcularAxisDevelopment("满13周岁", "0.3mm", "15.0mm", "22.4mm", "22.9mm"))
            add(MeanOfOcularAxisDevelopment("满14周岁", "0.3mm", "15.3mm", "22.7mm", "23.2mm"))
            add(
                MeanOfOcularAxisDevelopment(
                    "满15周岁", "0.2-0.3mm", "15.6mm", "23.0mm", "23.6mm"
                )
            )
            add(
                MeanOfOcularAxisDevelopment(
                    "满16周岁", "0.2-0.3mm", "15.85mm", "23.3mm", "23.9mm"
                )
            )
            add(MeanOfOcularAxisDevelopment("满17周岁", "0.2mm", "16.1mm", "23.5mm", "24.1mm"))
            add(MeanOfOcularAxisDevelopment("满18周岁", "0.2mm", "16.3mm", "23.7mm", "24.3mm"))
            add(MeanOfOcularAxisDevelopment("满19周岁", "0.1mm", "16.5mm", "23.8mm", "24.5mm"))
            add(MeanOfOcularAxisDevelopment("满20周岁", "停止", "16.6mm", "24.0mm", "*"))
        }

        mTable = findViewById(R.id.table_meanOfOcularAxisDevelopment)
        mTable.apply {
            setColumnNum(header.size)
            setRowNum(rowsValue.size)
            setHeader(header)
            addRows3(rowsValue)
        }
        // endregion
    }
}