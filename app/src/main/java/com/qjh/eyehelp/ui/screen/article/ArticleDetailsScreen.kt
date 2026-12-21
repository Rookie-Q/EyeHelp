package com.qjh.eyehelp.ui.screen.article

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import com.qjh.eyehelp.data.remote.ArticleDetailDto
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral700
import com.qjh.eyehelp.ui.theme.Neutral900

/**
 * 护眼文章详情：标题 + 分类/发布时间 + 摘要 + 正文分段。
 * 只负责渲染，文章内容与元信息由 ArticleDetailsViewModel 提供。
 */
@Composable
fun ArticleDetailsScreen(
    title: String,
    article: ArticleDetailDto?,
    meta: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = title,
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = EyeHelpSpacing.screenHorizontal),
        ) {
            Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
            Text(
                text = article?.title.orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
                color = Neutral900,
            )
            if (meta.isNotBlank()) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral400,
                )
            }
            val summary = article?.summary.orEmpty()
            if (summary.isNotBlank()) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Neutral700,
                    fontStyle = FontStyle.Italic,
                )
            }
            // 正文按空行分段，保留段落内的换行
            val paragraphs = article?.content
                ?.split("\n\n")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
            if (paragraphs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(EyeHelpSpacing.lg))
                Column(verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.md)) {
                    paragraphs.forEach { paragraph ->
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Neutral900,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(EyeHelpSpacing.xxl))
        }
    }
}
