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
import com.qjh.eyehelp.databinding.FragmentVisionRecordsBinding

/**
 * 视光档案Fragment
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class VisionRecordsFragment : Fragment() {

    private var _binding: FragmentVisionRecordsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVisionRecordsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // region titleView
        // 设置Title为“视光档案”
        binding.titleView.setTitle(getString(R.string.txt_visionRecords))
        // endregion

        // region panel_visionHealthRecords
        binding.panelVisionHealthRecords.setOnClickListener {
            val intent = Intent(requireActivity(), VisionHealthRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion

        // region panel_refractiveInterventionRecords
        binding.panelRefractiveInterventionRecords.setOnClickListener {
            val intent =
                Intent(requireActivity(), RefractiveInterventionRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion

        // region panel_eyeHealthDevelopmentRecords
        binding.panelEyeHealthDevelopmentRecords.setOnClickListener {
            val intent = Intent(requireActivity(), EyeHealthDevelopmentRecordsActivity::class.java)
            requireActivity().startActivity(intent)
        }
        // endregion
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
