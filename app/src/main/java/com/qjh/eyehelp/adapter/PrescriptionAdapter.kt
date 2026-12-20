package com.qjh.eyehelp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription.MedicinePrescriptionDetailsActivity
import com.qjh.eyehelp.bean.Prescription

/**
 * Prescription类的适配器
 * @author  qjh
 * @date    2022-01-01
 */
class PrescriptionAdapter(
    private val prescriptionList: List<Prescription>,
    private val activity: BaseActivity
) :
    RecyclerView.Adapter<PrescriptionAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mIvPrescriptionName: TextView = view.findViewById(R.id.tv_prescription_name)
        val mIvPrescriptionFunction: TextView = view.findViewById(R.id.tv_prescription_function)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prescription, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.bindingAdapterPosition
            val prescription = prescriptionList.getOrNull(position) ?: return@setOnClickListener
            // 打开配方详情页面
            val intent = Intent(activity, MedicinePrescriptionDetailsActivity::class.java)
            intent.putExtra("prescription_id", prescription.id)
            intent.putExtra("prescription_name", prescription.name)
            intent.putExtra("prescription_function", prescription.function)
            intent.putExtra("prescription_component", prescription.component)
            intent.putExtra("prescription_usage", buildUsage(prescription))
            activity.startActivity(intent)
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val prescription = prescriptionList[position]
        holder.mIvPrescriptionName.text = prescription.name
        holder.mIvPrescriptionFunction.text = prescription.function
    }

    override fun getItemCount() = prescriptionList.size

    /**
     * 服务端的用量、适用人群与注意事项一并展示在“用法用量”区块。
     */
    private fun buildUsage(prescription: Prescription): String {
        val details = mutableListOf(prescription.usage)
        prescription.dosage.takeIf { it.isNotBlank() }?.let { details += it }
        prescription.fitPeople.takeIf { it.isNotBlank() }?.let { details += "适用人群：$it" }
        prescription.note.takeIf { it.isNotBlank() }?.let { details += "注意：$it" }
        return details.filter { it.isNotBlank() }.joinToString("；")
    }
}
