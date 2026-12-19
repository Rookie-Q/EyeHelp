package com.qjh.eyehelp.fragment.main

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.main.visionRecords.EyeHealthDevelopmentRecordsActivity
import com.qjh.eyehelp.activities.main.visionRecords.RefractiveInterventionRecordsActivity
import com.qjh.eyehelp.activities.main.visionRecords.VisionHealthRecordsActivity
import kotlinx.android.synthetic.main.fragment_vision_records.*

/**
 * 视光档案Fragment
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionRecordsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_vision_records, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // region titleView
        // 设置Title为“视光档案”
        titleView.setTitle(getString(R.string.txt_visionRecords))
        // endregion

        // region panel_visionHealthRecords
        panel_visionHealthRecords.setOnClickListener {
            val intent = Intent(requireActivity(), VisionHealthRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion

        // region panel_refractiveInterventionRecords
        panel_refractiveInterventionRecords.setOnClickListener {
            val intent =
                Intent(requireActivity(), RefractiveInterventionRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion

        // region panel_eyeHealthDevelopmentRecords
        panel_eyeHealthDevelopmentRecords.setOnClickListener {
            val intent = Intent(requireActivity(), EyeHealthDevelopmentRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion
    }
}
