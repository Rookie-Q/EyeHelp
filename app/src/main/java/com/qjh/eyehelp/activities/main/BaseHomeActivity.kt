package com.qjh.eyehelp.activities.main

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentActivity
import com.qjh.eyehelp.activities.main.appointment.AppointmentDetailsActivity
import com.qjh.eyehelp.activities.main.homepage.article.ArticleActivity
import com.qjh.eyehelp.activities.main.homepage.article.ArticleDetailsActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.ClockInActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.medicinePrescription.MedicinePrescriptionActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.visionCenter.VisionCenterActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.visionStandard.VisionStandardActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.DataCollectionActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataMonitoring.DataMonitoringActivity
import com.qjh.eyehelp.activities.main.messageCenter.MessageCenterActivity
import com.qjh.eyehelp.activities.main.personal.EditUserInfoActivity
import com.qjh.eyehelp.activities.main.personal.FeedbackActivity
import com.qjh.eyehelp.activities.main.personal.SystemSettingActivity
import com.qjh.eyehelp.activities.main.visionRecords.EyeHealthDevelopmentRecordsActivity
import com.qjh.eyehelp.activities.main.visionRecords.RefractiveInterventionRecordsActivity
import com.qjh.eyehelp.activities.main.visionRecords.VisionHealthRecordsActivity
import com.qjh.eyehelp.bean.Appointment
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.ui.base.BaseViewModel
import com.qjh.eyehelp.ui.screen.appointment.AppointmentScreen
import com.qjh.eyehelp.ui.screen.appointment.AppointmentViewModel
import com.qjh.eyehelp.ui.screen.article.ArticleListViewModel
import com.qjh.eyehelp.ui.screen.home.HomeEntry
import com.qjh.eyehelp.ui.screen.home.HomeScreen
import com.qjh.eyehelp.ui.screen.main.MainScreen
import com.qjh.eyehelp.ui.screen.main.MainTab
import com.qjh.eyehelp.ui.screen.personal.PersonalEntry
import com.qjh.eyehelp.ui.screen.personal.PersonalScreen
import com.qjh.eyehelp.ui.screen.personal.PersonalViewModel
import com.qjh.eyehelp.ui.screen.visionrecords.VisionRecordEntry
import com.qjh.eyehelp.ui.screen.visionrecords.VisionRecordsScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 主界面Activity：四个标签页容器已迁移到 Compose（MainScreen），
 * 各标签的数据与跳转仍集中在这里，不再使用 Fragment。
 * @author  qjh
 * @date    2022-01-01
 * @update  2026-12-21
 */
class BaseHomeActivity : BaseActivity() {

    private val homeViewModel: ArticleListViewModel by viewModels()
    private val appointmentViewModel: AppointmentViewModel by viewModels()
    private val personalViewModel: PersonalViewModel by viewModels()

    /** 当前选中的底部标签，切换时同步刷新对应标签的数据 */
    private var selectedTab by mutableStateOf(MainTab.HOME)

    // 系统图片选择器，选中后直接上传头像
    private val pickAvatar =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                uploadAvatar(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            LoginUtils.onBackPressed(this@BaseHomeActivity) // 按两下Back键才退出
        }
        setContent {
            EyeHelpTheme {
                MainScreen(
                    selectedTab = selectedTab,
                    onTabSelected = ::switchTab,
                ) { tab ->
                    when (tab) {
                        MainTab.HOME -> HomeTab()
                        MainTab.VISION_RECORDS -> VisionRecordsTab()
                        MainTab.APPOINTMENT -> AppointmentTab()
                        MainTab.PERSONAL -> PersonalTab()
                    }
                }
            }
        }
        observeViewModel(homeViewModel)
        observeViewModel(appointmentViewModel)
        observeViewModel(personalViewModel)
        homeViewModel.refresh() // 从服务端加载文章数据
    }

    override fun onResume() {
        super.onResume()
        // 从二级页返回时同步当前标签的最新数据
        when (selectedTab) {
            MainTab.APPOINTMENT -> appointmentViewModel.refresh()
            MainTab.PERSONAL -> personalViewModel.refresh()
            else -> Unit
        }
    }

    /** 切换标签：首次进入预约 / 个人中心时拉取数据 */
    private fun switchTab(tab: MainTab) {
        selectedTab = tab
        when (tab) {
            MainTab.APPOINTMENT -> appointmentViewModel.refresh()
            MainTab.PERSONAL -> personalViewModel.refresh()
            else -> Unit
        }
    }

    @Composable
    private fun HomeTab() {
        val articles by homeViewModel.articles.collectAsStateWithLifecycle()
        HomeScreen(
            articles = articles,
            onBannerClick = { page -> articles.getOrNull(page)?.let(::openArticle) },
            onMoreArticles = {
                startActivity(Intent(this, ArticleActivity::class.java))
            },
            onMessageClick = {
                startActivity(Intent(this, MessageCenterActivity::class.java))
            },
            onArticleClick = ::openArticle,
            onEntryClick = ::openHomeEntry,
        )
    }

    @Composable
    private fun VisionRecordsTab() {
        VisionRecordsScreen(
            onMessageClick = {
                startActivity(Intent(this, MessageCenterActivity::class.java))
            },
            onEntryClick = ::openRecords,
        )
    }

    @Composable
    private fun AppointmentTab() {
        val state by appointmentViewModel.state.collectAsStateWithLifecycle()
        AppointmentScreen(
            type = state.type,
            appointments = state.appointments,
            loaded = state.loaded,
            onMessageClick = {
                startActivity(Intent(this, MessageCenterActivity::class.java))
            },
            onTypeChange = appointmentViewModel::setType,
            onNewAppointment = {
                startActivity(Intent(this, AppointmentActivity::class.java))
            },
            onOpenDetails = ::openAppointmentDetails,
        )
    }

    @Composable
    private fun PersonalTab() {
        val state by personalViewModel.state.collectAsStateWithLifecycle()
        PersonalScreen(
            name = state.name,
            phone = state.phone,
            avatarUrl = state.avatarUrl,
            onMessageClick = {
                startActivity(Intent(this, MessageCenterActivity::class.java))
            },
            onAvatarClick = { pickAvatar.launch("image/*") },
            onEditClick = {
                startActivity(Intent(this, EditUserInfoActivity::class.java))
            },
            onEntryClick = ::openPersonalEntry,
        )
    }

    /** 只监听错误提示，成功态由界面状态直接刷新 */
    private fun observeViewModel(viewModel: BaseViewModel) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.error.collect { error ->
                        if (error != null) {
                            ToastUtils.showShortCenter(this@BaseHomeActivity, error)
                            viewModel.consumeError()
                        }
                    }
                }
                launch {
                    viewModel.errorRes.collect { errorRes ->
                        if (errorRes != null) {
                            ToastUtils.showShortCenter(
                                this@BaseHomeActivity,
                                getString(errorRes),
                            )
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }

    /** 打开文章详情：没有服务端 id 的本地文章不跳转 */
    private fun openArticle(article: Article) {
        if (article.remoteId <= 0L) {
            return
        }
        val intent = Intent(this, ArticleDetailsActivity::class.java).apply {
            putExtra("articleId", article.remoteId)
            putExtra("articleTitle", article.title)
        }
        startActivity(intent)
    }

    /** 首页各功能入口的统一跳转 */
    private fun openHomeEntry(entry: HomeEntry) {
        val target = when (entry) {
            HomeEntry.VISION_CENTER -> VisionCenterActivity::class.java
            HomeEntry.MEDICINE_PRESCRIPTION -> MedicinePrescriptionActivity::class.java
            HomeEntry.CLOCK_IN -> ClockInActivity::class.java
            HomeEntry.VISION_STANDARD -> VisionStandardActivity::class.java
            HomeEntry.DATA_COLLECTION -> DataCollectionActivity::class.java
            HomeEntry.HEALTH_ASSESSMENT -> HealthSelfAssessmentActivity::class.java
            HomeEntry.DATA_MONITORING -> DataMonitoringActivity::class.java
            HomeEntry.APPOINTMENT -> AppointmentActivity::class.java
        }
        startActivity(Intent(this, target))
    }

    /** 三类档案的统一跳转 */
    private fun openRecords(entry: VisionRecordEntry) {
        val target = when (entry) {
            VisionRecordEntry.VISION_HEALTH -> VisionHealthRecordsActivity::class.java
            VisionRecordEntry.REFRACTIVE_INTERVENTION -> RefractiveInterventionRecordsActivity::class.java
            VisionRecordEntry.EYE_HEALTH_DEVELOPMENT -> EyeHealthDevelopmentRecordsActivity::class.java
        }
        startActivity(Intent(this, target))
    }

    /** 打开预约详情：详情页沿用 Intent 传参，日期与时间按空格拆分 */
    private fun openAppointmentDetails(appointment: Appointment) {
        val parts = appointment.time.split(" ")
        val intent = Intent(this, AppointmentDetailsActivity::class.java).apply {
            putExtra("appointmentId", appointment.remoteId)
            putExtra("location", appointment.location)
            putExtra("physician", appointment.physician)
            putExtra("hospital", appointment.hospital)
            putExtra("type", appointment.type)
            putExtra("contactNumber", appointment.contactNumber)
            putExtra("familyMember", appointment.familyMember)
            putExtra("note", appointment.note)
            putExtra("date", parts.getOrNull(0).orEmpty())
            putExtra("time", parts.getOrNull(1).orEmpty())
            putExtra("state", appointment.state)
            putExtra("submitTime", appointment.submitTime)
        }
        startActivity(intent)
    }

    /** 个人中心功能列表的统一跳转 */
    private fun openPersonalEntry(entry: PersonalEntry) {
        val target = when (entry) {
            PersonalEntry.PROFILE -> EditUserInfoActivity::class.java
            PersonalEntry.FEEDBACK -> FeedbackActivity::class.java
            PersonalEntry.SETTINGS -> SystemSettingActivity::class.java
        }
        startActivity(Intent(this, target))
    }

    /**
     * 读取所选图片并交给 ViewModel 上传，成功后状态流会自动刷新头像。
     */
    private fun uploadAvatar(uri: Uri) {
        lifecycleScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }
            if (bytes == null) {
                ToastUtils.showShortCenter(this@BaseHomeActivity, getString(R.string.txt_changeFailed))
                return@launch
            }
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            personalViewModel.uploadAvatar(bytes, mimeType)
        }
    }
}
