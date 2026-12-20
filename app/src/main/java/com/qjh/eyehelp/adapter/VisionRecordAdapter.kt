package com.qjh.eyehelp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.data.remote.VisionRecordDto
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 服务端视力记录列表适配器。
 */
class VisionRecordAdapter(
    private var records: List<VisionRecordDto> = emptyList(),
) : RecyclerView.Adapter<VisionRecordAdapter.ViewHolder>() {

    private val timeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvDate: TextView = view.findViewById(R.id.tv_visionRecord_date)
        val mTvAcuity: TextView = view.findViewById(R.id.tv_visionRecord_acuity)
        val mTvCorrected: TextView = view.findViewById(R.id.tv_visionRecord_corrected)
        val mTvAxial: TextView = view.findViewById(R.id.tv_visionRecord_axial)
        val mTvIop: TextView = view.findViewById(R.id.tv_visionRecord_iop)
        val mTvNote: TextView = view.findViewById(R.id.tv_visionRecord_note)
    }

    fun submit(list: List<VisionRecordDto>) {
        records = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_vision_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        val context = holder.itemView.context
        holder.mTvDate.text = formatTime(record.measuredAt)
        holder.mTvAcuity.text = context.getString(
            R.string.txt_recordAcuity,
            pair(record.visualAcuityLeft, record.visualAcuityRight),
        )
        holder.mTvCorrected.text = context.getString(
            R.string.txt_recordCorrected,
            pair(record.correctedVisionLeft, record.correctedVisionRight),
        )
        holder.mTvAxial.text = context.getString(
            R.string.txt_recordAxial,
            pair(record.axialLengthLeft, record.axialLengthRight),
        )
        holder.mTvIop.text = context.getString(
            R.string.txt_recordIop,
            pair(record.intraocularPressureLeft, record.intraocularPressureRight),
        )
        holder.mTvNote.text = record.note.orEmpty()
        holder.mTvNote.visibility = if (record.note.isNullOrBlank()) View.GONE else View.VISIBLE
    }

    override fun getItemCount() = records.size

    private fun pair(left: Double?, right: Double?): String = "L ${left.text()}   R ${right.text()}"

    private fun Double?.text(): String {
        if (this == null) {
            return "—"
        }
        return String.format(Locale.US, "%.2f", this).trimEnd('0').trimEnd('.')
    }

    private fun formatTime(raw: String): String =
        runCatching { timeFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)
}
