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
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.Prescription

/**
 * Prescription类的适配器
 * @author  qjh
 * @date    2022-01-01
 */
class PrescriptionAdapter(
    private val prescriptionList: List<Prescription>,
    private val activity: BaseActivity,
    private val type: String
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
            val position = viewHolder.adapterPosition
            if (position == 0 && type == MyApplication.PRESCRIPTION_TYPE_RECOMMENDED) {
                // 打开配方详情页面
                val intent = Intent(activity, MedicinePrescriptionDetailsActivity::class.java)
                intent.putExtra("prescription_id", prescriptionList[position].id)
                intent.putExtra("prescription_name", prescriptionList[position].name)
                intent.putExtra("prescription_function", prescriptionList[position].function)
                intent.putExtra("prescription_component", prescriptionList[position].component)
                intent.putExtra("prescription_usage", prescriptionList[position].usage)
                activity.startActivity(intent)
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val prescription = prescriptionList[position]
        holder.mIvPrescriptionName.text = prescription.name
        holder.mIvPrescriptionFunction.text = prescription.function
    }

    override fun getItemCount() = prescriptionList.size
}