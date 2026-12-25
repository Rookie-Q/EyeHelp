package com.qjh.eyehelp.ui.screen.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.Article
import com.qjh.eyehelp.data.remote.VisionRecordDto
import com.qjh.eyehelp.ui.components.EyeHelpTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral100
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral500
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.Teal100
import com.qjh.eyehelp.ui.theme.Teal500
import com.qjh.eyehelp.ui.theme.Teal600
import com.qjh.eyehelp.ui.theme.White
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val HOME_ARTICLE_COUNT = 3

/** 首页采用扁平分区，不再用大卡片堆叠内容。 */
@Composable
fun HomeScreen(
    articles: List<Article>,
    latestRecord: VisionRecordDto?,
    visionLoaded: Boolean,
    completedTaskCount: Int,
    totalTaskCount: Int,
    onRecordVision: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenEyeCare: () -> Unit,
    onOpenAssessment: () -> Unit,
    onMoreArticles: () -> Unit,
    onMessageClick: () -> Unit,
    onArticleClick: (Article) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(White),
        contentPadding = PaddingValues(bottom = EyeHelpSpacing.lg),
    ) {
        item {
            EyeHelpTopBar(
                title = stringResource(R.string.txt_homepage),
                onMessageClick = onMessageClick,
            )
        }
        item {
            VisionSummarySection(
                record = latestRecord,
                loaded = visionLoaded,
                onRecordVision = onRecordVision,
                onOpenRecords = onOpenRecords,
            )
        }
        item { HorizontalDivider(thickness = 1.dp, color = Neutral100) }
        item {
            EyeCareSummarySection(
                completedTaskCount = completedTaskCount,
                totalTaskCount = totalTaskCount,
                onOpenEyeCare = onOpenEyeCare,
                onOpenAssessment = onOpenAssessment,
            )
        }
        item { HorizontalDivider(thickness = 8.dp, color = Neutral50) }
        item {
            SectionHeader(
                title = stringResource(R.string.txt_eyeHelpArticle),
                onMoreClick = onMoreArticles,
            )
        }
        val homeArticles = articles.take(HOME_ARTICLE_COUNT)
        if (homeArticles.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.home_articles_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral500,
                    modifier = Modifier.padding(EyeHelpSpacing.screenHorizontal),
                )
            }
        } else {
            items(homeArticles, key = { it.remoteId }) { article ->
                ArticleRow(article = article, onClick = { onArticleClick(article) })
            }
        }
    }
}

@Composable
private fun VisionSummarySection(
    record: VisionRecordDto?,
    loaded: Boolean,
    onRecordVision: () -> Unit,
    onOpenRecords: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Teal100.copy(alpha = 0.32f))
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.lg),
    ) {
        SectionTitleRow(
            title = stringResource(R.string.home_vision_title),
            action = stringResource(R.string.home_view_records),
            onAction = onOpenRecords,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
        when {
            record != null -> {
                Text(
                    text = stringResource(R.string.home_latest_date, formatRecordDate(record.measuredAt)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                Text(
                    text = stringResource(R.string.txt_visualAcuity),
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral500,
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    HomeEyeValue(
                        label = stringResource(R.string.vision_left_eye_label),
                        value = record.visualAcuityLeft,
                        modifier = Modifier.weight(1f),
                    )
                    HomeEyeValue(
                        label = stringResource(R.string.vision_right_eye_label),
                        value = record.visualAcuityRight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            loaded -> Text(
                text = stringResource(R.string.home_vision_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
            else -> Text(
                text = stringResource(R.string.home_vision_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
        }
        Text(
            text = stringResource(R.string.home_record_vision),
            style = MaterialTheme.typography.labelLarge,
            color = Teal600,
            modifier = Modifier
                .clickable(onClick = onRecordVision)
                .padding(vertical = EyeHelpSpacing.sm),
        )
    }
}

@Composable
private fun HomeEyeValue(label: String, value: Double, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Neutral500,
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = Teal600,
        )
    }
}

@Composable
private fun EyeCareSummarySection(
    completedTaskCount: Int,
    totalTaskCount: Int,
    onOpenEyeCare: () -> Unit,
    onOpenAssessment: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.lg),
    ) {
        SectionTitleRow(
            title = stringResource(R.string.home_eye_task_title),
            action = stringResource(R.string.home_open_eye_care),
            onAction = onOpenEyeCare,
        )
        Spacer(modifier = Modifier.height(EyeHelpSpacing.md))
        if (totalTaskCount > 0) {
            Text(
                text = stringResource(
                    R.string.home_eye_task_progress,
                    completedTaskCount,
                    totalTaskCount,
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = Neutral900,
            )
            Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
            LinearProgressIndicator(
                progress = { completedTaskCount.toFloat() / totalTaskCount },
                modifier = Modifier.fillMaxWidth(),
                color = Teal500,
            )
        } else {
            Text(
                text = stringResource(R.string.home_eye_task_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = Neutral500,
            )
        }
        Text(
            text = stringResource(R.string.home_assessment),
            style = MaterialTheme.typography.labelLarge,
            color = Teal600,
            modifier = Modifier
                .clickable(onClick = onOpenAssessment)
                .padding(vertical = EyeHelpSpacing.sm),
        )
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    action: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = action,
            style = MaterialTheme.typography.labelLarge,
            color = Teal600,
            modifier = Modifier
                .clickable(onClick = onAction)
                .padding(vertical = EyeHelpSpacing.xs),
        )
    }
}

@Composable
private fun SectionHeader(title: String, onMoreClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Teal500),
        )
        Spacer(modifier = Modifier.width(EyeHelpSpacing.sm))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Neutral900,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.txt_more),
            style = MaterialTheme.typography.bodySmall,
            color = Neutral500,
            modifier = Modifier.clickable(onClick = onMoreClick),
        )
    }
}

@Composable
private fun ArticleRow(article: Article, onClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = EyeHelpSpacing.screenHorizontal, vertical = EyeHelpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(article.imageId),
                contentDescription = article.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 104.dp, height = 70.dp)
                    .clip(EyeHelpShapes.medium),
            )
            Spacer(modifier = Modifier.width(EyeHelpSpacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Neutral900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(EyeHelpSpacing.xs))
                Text(
                    text = article.abstract,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral400,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 136.dp),
            thickness = 1.dp,
            color = Neutral100,
        )
    }
}

private fun formatRecordDate(raw: String): String =
    runCatching { HOME_DATE_FORMATTER.format(Instant.parse(raw)) }.getOrDefault(raw)

private val HOME_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault())
