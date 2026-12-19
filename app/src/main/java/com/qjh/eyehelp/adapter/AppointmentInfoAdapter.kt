package com.qjh.eyehelp.adapter

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.lljjcoder.bean.CityBean
import com.lljjcoder.bean.DistrictBean
import com.lljjcoder.bean.ProvinceBean
import com.lljjcoder.Interface.OnCityItemClickListener
import com.lljjcoder.style.cityjd.JDCityConfig
import com.lljjcoder.style.cityjd.JDCityPicker
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.application.MyApplication
import com.qjh.eyehelp.bean.AppointmentInfo
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.wx.wheelview.widget.WheelViewDialog
import java.util.Calendar
import android.util.TypedValue
import android.widget.ImageView
import com.qjh.eyehelp.bean.Appointment


/**
 * AppointmentInfo类的适配器
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class AppointmentInfoAdapter(
    private val activity: BaseActivity,
    private val appointmentInfoList: List<AppointmentInfo>,
    private val isDataCollection: Boolean
) :
    RecyclerView.Adapter<AppointmentInfoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val mTvItemTitle: TextView = view.findViewById(R.id.tv_appointmentInfo_itemTitle)
        val mTvItemValue: TextView = view.findViewById(R.id.tv_appointmentInfo_itemValue)
        val mIvItemSelect: ImageView = view.findViewById(R.id.iv_appointmentInfo_itemSelect)
    }

    private val unSelectedItemIndexList = ArrayList<Int>()

    init {
        for (i in appointmentInfoList.indices) {
            unSelectedItemIndexList.add(i) // 刚开始所有项都未被选择
        }
    }

    /**
     * 检查是否还有选项未选择
     * @return [Boolean] true = 所有选项已选择
     */
    fun isAllItemsSelected() =
        if (unSelectedItemIndexList.isNotEmpty()) {
            val text = "${activity.getString(R.string.txt_selectPlease)} " +
                    appointmentInfoList[unSelectedItemIndexList[0]].itemText
            ToastUtils.showShortBottom(activity, text)
            false
        } else {
            appointmentValues["time"] = "$appointmentDate $appointmentTime:00"
            appointmentValues["state"] = "processing"
            appointmentValues["submitTime"] = DateTimeUtils.getFormattedDateTime()
            true
        }

    /**
     * 将已选择的项从未选择列表中移除
     */
    private fun removeSelectedIndex(index: Int) {
        if (unSelectedItemIndexList.contains(index)) {
            unSelectedItemIndexList.remove(index)
        }
    }

    private val appointmentValues = HashMap<String, String>()
    private lateinit var appointmentDate: String
    private lateinit var appointmentTime: String
    /**
     * 返回所填写的预约信息，调用前请先保证isAllItemsSelected() == true
     */
    fun getAppointmentValues() = appointmentValues


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_appointment_info, parent, false)
        val viewHolder = ViewHolder(view)
        viewHolder.itemView.setOnClickListener {
            val position = viewHolder.adapterPosition
            var valuesIdx: String = ""

            val data = ArrayList<String>() // 将某项中可选择的值存入data中
            val wheelViewDialog = WheelViewDialog(activity)
            val size = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                5f,
                activity.resources.displayMetrics
            ).toInt()
            wheelViewDialog.setTextSize(size)
            wheelViewDialog.setButtonSize(size)
            wheelViewDialog.setButtonText(activity.getString(R.string.txt_ok))
            wheelViewDialog.setLoop(false)
            wheelViewDialog.setDialogStyle(activity.getColor(R.color.colorPrimaryGreen))
            wheelViewDialog.setOnDialogItemClickListener { pos, _ ->
                viewHolder.mTvItemValue.text = data[pos] // 将选择的值显示出来
                appointmentValues[valuesIdx] = data[pos]
                removeSelectedIndex(position)
            }
            val title = appointmentInfoList[position].itemText
            when (position) {
                0 -> {
                    // 所在地区
                    val cityPicker = JDCityPicker()
                    val jdCityConfig = JDCityConfig.Builder().build()
                    jdCityConfig.showType = JDCityConfig.ShowType.PRO_CITY_DIS
                    cityPicker.init(activity)
                    cityPicker.setConfig(jdCityConfig)
                    cityPicker.setOnCityItemClickListener(object : OnCityItemClickListener() {
                        override fun onSelected(
                            province: ProvinceBean,
                            city: CityBean,
                            district: DistrictBean
                        ) {
                            val address = "${province.name} ${city.name} ${district.name}"
                            viewHolder.mTvItemValue.text = address
                            appointmentValues["location"] = address
                            removeSelectedIndex(position)
                        }
                    })
                    cityPicker.showCityPicker()
                }
                1 -> {
                    // 预约门店
                    data.clear()
                    data.add("南京市第一医院")
                    data.add("南京市第二中医院")
                    data.add("南京市鼓楼医院")
                    data.add("南京市中西医结合医院")
                    data.add("南京医科大学第二附属医院")
                    data.add("江苏省人民医院")
                    data.add("江苏省中医院")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    valuesIdx = "hospital"
                }
                2 -> {
                    // 预约医师
                    data.clear()
                    data.add("张医生")
                    data.add("李医生")
                    data.add("王医生")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    valuesIdx = "physician"
                }
                3 -> {
                    // 预约类型
                    if (!isDataCollection) {
                        data.clear()
                        data.add("检查预约")
                        data.add("训练预约")
                        wheelViewDialog.setTitle(title)
                        wheelViewDialog.setItems(data)
                        wheelViewDialog.show()
                        valuesIdx = "type"
                    }
                }
                4 -> {
                    // 联系电话
                    data.clear()
                    val myApplication = activity.applicationContext as MyApplication
                    data.add(myApplication.getLoginUser().phoneNumber)
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    valuesIdx = "contactNumber"
                }
                5 -> {
                    // 家庭成员
                    data.clear()
                    data.add("李花")
                    data.add("张强")
                    data.add("张小强")
                    data.add("张小花")
                    wheelViewDialog.setTitle(title)
                    wheelViewDialog.setItems(data)
                    wheelViewDialog.show()
                    valuesIdx = "familyMember"
                }
                6 -> {
                    // 预约日期
                    val calendar = Calendar.getInstance()
                    val dialog = DatePickerDialog(
                        activity,
                        DatePickerDialog.OnDateSetListener { _, year, monthOfYear, dayOfMonth ->
                            val date = "$year-${monthOfYear + 1}-$dayOfMonth"
                            val hours = DateTimeUtils.compareDate(date)
                            when {
                                hours < 0 -> // 预约的日期应超过当前日期
                                    ToastUtils.showShortBottom(
                                        activity,
                                        activity.getString(R.string.txt_dateWrong_late)
                                    )
                                hours < 48 -> // 预约日期需比当前日期晚48小时
                                    ToastUtils.showShortBottom(
                                        activity,
                                        activity.getString(R.string.txt_dateWrong_48)
                                    )
                                else -> {
                                    viewHolder.mTvItemValue.text = date
                                    appointmentDate = date
                                    removeSelectedIndex(position)
                                }
                            }
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    dialog.show()
                }
                7 -> {
                    // 预约时间
                    val calendar = Calendar.getInstance()
                    calendar.timeInMillis = System.currentTimeMillis()
                    var myHour = calendar.get(Calendar.HOUR_OF_DAY)
                    var myMinute = calendar.get(Calendar.MINUTE)
                    TimePickerDialog(
                        activity,
                        TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                            calendar.timeInMillis = System.currentTimeMillis()
                            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0)
                            calendar.set(Calendar.MILLISECOND, 0)
                            myHour = calendar.get(Calendar.HOUR_OF_DAY)
                            myMinute = calendar.get(Calendar.MINUTE)
                            // ***有BUG，判断第一个判断应结合时间决定
//                            if (DateTimeUtils.compareTime(myHour, myMinute) < 0) {
//                                // 预约的时间应超过当前时间
//                                ToastUtils.showShortBottom(
//                                    activity,
//                                    activity.getString(R.string.txt_timeWrong_late)
//                                )
//                            } else
                            if (myHour <= 8 || myHour >= 22) {
                                // 工作时间为8:00-22:00
                                ToastUtils.showShortBottom(
                                    activity,
                                    activity.getString(R.string.txt_timeWrong_work)
                                )
                            } else {
                                val time = DateTimeUtils.getFormattedTime(calendar.time)
                                viewHolder.mTvItemValue.text = time
                                appointmentTime = time
                                removeSelectedIndex(position)
                            }
                        }, myHour, myMinute, true
                    ).show()
                }
            }
        }
        return viewHolder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val appointmentInfo = appointmentInfoList[position]
        holder.mTvItemTitle.text = appointmentInfo.itemText
        holder.mTvItemValue.text = appointmentInfo.itemValue
        if (isDataCollection && position == 3) {
            // 线下数据采集，设置预约类型为检查预约
            holder.mIvItemSelect.visibility = View.GONE
            holder.mTvItemValue.text = "检查预约"
            appointmentValues["type"] = "检查预约"
            removeSelectedIndex(position)
        }
    }

    override fun getItemCount() = appointmentInfoList.size
}