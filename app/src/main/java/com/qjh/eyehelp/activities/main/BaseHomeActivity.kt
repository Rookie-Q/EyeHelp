package com.qjh.eyehelp.activities.main

import android.app.Activity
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
import com.qjh.eyehelp.activities.main.homepage.article.ArticleActivity
import com.qjh.eyehelp.activities.main.homepage.article.ArticleDetailsActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.AddClockInTaskActivity
import com.qjh.eyehelp.activities.main.homepage.basicFunction.clockIn.ClockInTaskDetailsActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.HealthSelfAssessmentActivity
import com.qjh.eyehelp.activities.main.homepage.selfHelpFunction.dataCollection.WriteVisionDataActivity
import com.qjh.eyehelp.activities.main.messageCenter.MessageCenterActivity
import com.qjh.eyehelp.activities.main.personal.EditUserInfoActivity
import com.qjh.eyehelp.activities.main.personal.FeedbackActivity
import com.qjh.eyehelp.activities.main.personal.SystemSettingActivity
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.ui.base.BaseViewModel
import com.qjh.eyehelp.ui.screen.article.ArticleListViewModel
import com.qjh.eyehelp.ui.screen.clockin.ClockInScreen
import com.qjh.eyehelp.ui.screen.clockin.ClockInTaskItem
import com.qjh.eyehelp.ui.screen.clockin.ClockInViewModel
import com.qjh.eyehelp.ui.screen.home.HomeScreen
import com.qjh.eyehelp.ui.screen.main.MainScreen
import com.qjh.eyehelp.ui.screen.main.MainTab
import com.qjh.eyehelp.ui.screen.personal.PersonalEntry
import com.qjh.eyehelp.ui.screen.personal.PersonalScreen
import com.qjh.eyehelp.ui.screen.personal.PersonalViewModel
import com.qjh.eyehelp.ui.screen.vision.VisionRecordsViewModel
import com.qjh.eyehelp.ui.screen.visionrecords.VisionRecordsScreen
import com.qjh.eyehelp.ui.theme.EyeHelpTheme
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.utils.login.LoginUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 主界面：首页、视力档案、护眼计划、我的四个主模块。 */
class BaseHomeActivity : BaseActivity() {

    private val homeViewModel: ArticleListViewModel by viewModels()
    private val visionRecordsViewModel: VisionRecordsViewModel by viewModels()
    private val clockInViewModel: ClockInViewModel by viewModels()
    private val personalViewModel: PersonalViewModel by viewModels()

    private var selectedTab by mutableStateOf(MainTab.HOME)

    private val recordVisionLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                visionRecordsViewModel.refresh()
            }
        }

    private val eyeCareLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                clockInViewModel.refreshTasks()
            }
        }

    private val pickAvatar =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                uploadAvatar(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this) {
            LoginUtils.onBackPressed(this@BaseHomeActivity)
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
                        MainTab.EYE_CARE -> EyeCareTab()
                        MainTab.PERSONAL -> PersonalTab()
                    }
                }
            }
        }
        observeViewModel(homeViewModel)
        observeViewModel(visionRecordsViewModel)
        observeViewModel(clockInViewModel)
        observeViewModel(personalViewModel)
        homeViewModel.refresh()
        visionRecordsViewModel.refresh()
        clockInViewModel.refresh()
    }

    override fun onResume() {
        super.onResume()
        when (selectedTab) {
            MainTab.EYE_CARE -> clockInViewModel.refresh()
            MainTab.PERSONAL -> personalViewModel.refresh()
            else -> Unit
        }
    }

    private fun switchTab(tab: MainTab) {
        selectedTab = tab
        when (tab) {
            MainTab.VISION_RECORDS -> visionRecordsViewModel.refresh()
            MainTab.EYE_CARE -> clockInViewModel.refresh()
            MainTab.PERSONAL -> personalViewModel.refresh()
            else -> Unit
        }
    }

    @Composable
    private fun HomeTab() {
        val articles by homeViewModel.articles.collectAsStateWithLifecycle()
        val visionState by visionRecordsViewModel.state.collectAsStateWithLifecycle()
        val clockInState by clockInViewModel.state.collectAsStateWithLifecycle()
        HomeScreen(
            articles = articles,
            latestRecord = visionState.records.firstOrNull(),
            visionLoaded = visionState.loaded,
            completedTaskCount = clockInState.tasks.count { it.id in clockInState.completedTaskIds },
            totalTaskCount = clockInState.tasks.size,
            onRecordVision = ::openVisionRecordEditor,
            onOpenRecords = { switchTab(MainTab.VISION_RECORDS) },
            onOpenEyeCare = { switchTab(MainTab.EYE_CARE) },
            onOpenAssessment = ::openAssessment,
            onMoreArticles = {
                startActivity(Intent(this, ArticleActivity::class.java))
            },
            onMessageClick = ::openMessageCenter,
            onArticleClick = ::openArticle,
        )
    }

    @Composable
    private fun VisionRecordsTab() {
        val state by visionRecordsViewModel.state.collectAsStateWithLifecycle()
        VisionRecordsScreen(
            state = state,
            onMessageClick = ::openMessageCenter,
            onAddRecord = ::openVisionRecordEditor,
            onMetricChange = visionRecordsViewModel::setMetric,
        )
    }

    @Composable
    private fun EyeCareTab() {
        val state by clockInViewModel.state.collectAsStateWithLifecycle()
        ClockInScreen(
            state = state,
            onBack = null,
            onTaskClick = ::openTaskDetails,
            onAddTask = {
                eyeCareLauncher.launch(Intent(this, AddClockInTaskActivity::class.java))
            },
            onOpenAssessment = ::openAssessment,
            onMessageClick = ::openMessageCenter,
        )
    }

    @Composable
    private fun PersonalTab() {
        val state by personalViewModel.state.collectAsStateWithLifecycle()
        PersonalScreen(
            name = state.name,
            phone = state.phone,
            avatarUrl = state.avatarUrl,
            onMessageClick = ::openMessageCenter,
            onAvatarClick = { pickAvatar.launch("image/*") },
            onEditClick = {
                startActivity(Intent(this, EditUserInfoActivity::class.java))
            },
            onEntryClick = ::openPersonalEntry,
        )
    }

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
                            ToastUtils.showShortCenter(this@BaseHomeActivity, getString(errorRes))
                            viewModel.consumeError()
                        }
                    }
                }
            }
        }
    }

    private fun openMessageCenter() {
        startActivity(Intent(this, MessageCenterActivity::class.java))
    }

    private fun openVisionRecordEditor() {
        recordVisionLauncher.launch(Intent(this, WriteVisionDataActivity::class.java))
    }

    private fun openAssessment() {
        startActivity(Intent(this, HealthSelfAssessmentActivity::class.java))
    }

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

    private fun openTaskDetails(task: ClockInTaskItem) {
        if (task.remoteId <= 0L) {
            return
        }
        val intent = Intent(this, ClockInTaskDetailsActivity::class.java).apply {
            putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_ID, task.remoteId)
            putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_TITLE, task.title)
            putExtra(ClockInTaskDetailsActivity.EXTRA_TASK_DESCRIPTION, task.description)
            putExtra(ClockInTaskDetailsActivity.EXTRA_TARGET_MINUTES, task.targetMinutes)
            putExtra(
                ClockInTaskDetailsActivity.EXTRA_TASK_STATE,
                getString(
                    if (task.clockedIn) {
                        R.string.clockInTask_state_clockedIn
                    } else {
                        R.string.clockInTask_state_notClockedIn
                    },
                ),
            )
        }
        eyeCareLauncher.launch(intent)
    }

    private fun openPersonalEntry(entry: PersonalEntry) {
        val target = when (entry) {
            PersonalEntry.PROFILE -> EditUserInfoActivity::class.java
            PersonalEntry.FEEDBACK -> FeedbackActivity::class.java
            PersonalEntry.SETTINGS -> SystemSettingActivity::class.java
        }
        startActivity(Intent(this, target))
    }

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
