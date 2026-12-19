package com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard

import android.os.Bundle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.bean.visionStandard.PhysiologicalDiopterDevelopmentStandard
import com.qjh.eyehelp.bean.visionStandard.VisionDevelopmentStandard
import com.qjh.eyehelp.view.TableTitleView
import com.qjh.eyehelp.view.TableView
import com.qjh.eyehelp.view.TitleBackView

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

        // region mTable1
        var header = listOf("年龄", "视力标准(D)")
        val rowsValue1 = ArrayList<VisionDevelopmentStandard>()
        rowsValue1.apply {
            add(VisionDevelopmentStandard("1个月", "光感与手动"))
            add(VisionDevelopmentStandard("2个月", "0.01"))
            add(VisionDevelopmentStandard("3个月", "0.02"))
            add(VisionDevelopmentStandard("4个月", "0.04"))
            add(VisionDevelopmentStandard("6个月", "0.06-0.08"))
            add(VisionDevelopmentStandard("8个月", "0.1"))
            add(VisionDevelopmentStandard("10个月", "0.1-0.15"))
            add(VisionDevelopmentStandard("1周岁", "0.2-0.25"))
            add(VisionDevelopmentStandard("2周岁", "0.5"))
            add(VisionDevelopmentStandard("3周岁", "0.6"))
            add(VisionDevelopmentStandard("4周岁", "0.8"))
            add(VisionDevelopmentStandard("5周岁", "1.0"))
            add(VisionDevelopmentStandard("6周岁", "1.2"))
        }

        mTable1 = findViewById(R.id.table_visionDevelopmentStandard)
        mTable1.apply {
            setColumnNum(header.size)
            setRowNum(rowsValue1.size)
            setHeader(header)
            addRows1(rowsValue1)
        }
        // endregion

        // region mTable2
        header = listOf("年龄", "生理屈光度(D)")
        val rowsValue2 = ArrayList<PhysiologicalDiopterDevelopmentStandard>()
        rowsValue2.apply {
            add(PhysiologicalDiopterDevelopmentStandard("4-5岁", "+2.10 - +2.20"))
            add(PhysiologicalDiopterDevelopmentStandard("6-7岁", "+1.75 - +2.00"))
            add(PhysiologicalDiopterDevelopmentStandard("8岁", "+1.50"))
            add(PhysiologicalDiopterDevelopmentStandard("9岁", "+1.25"))
            add(PhysiologicalDiopterDevelopmentStandard("10岁", "+1.00"))
            add(PhysiologicalDiopterDevelopmentStandard("11岁", "+0.75"))
            add(PhysiologicalDiopterDevelopmentStandard("12岁", "+0.50"))
        }

        mTable2 = findViewById(R.id.table_physiologicalDiopterDevelopmentStandard)
        mTable2.apply {
            setColumnNum(header.size)
            setRowNum(rowsValue2.size)
            setHeader(header)
            addRows2(rowsValue2)
        }
        // endregion
    }
}