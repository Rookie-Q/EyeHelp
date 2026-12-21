package com.qjh.eyehelp.ui.screen.article

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.qjh.eyehelp.ui.components.EyeHelpBackTopBar
import com.qjh.eyehelp.ui.theme.EyeHelpShapes
import com.qjh.eyehelp.ui.theme.EyeHelpSpacing
import com.qjh.eyehelp.ui.theme.Neutral400
import com.qjh.eyehelp.ui.theme.Neutral50
import com.qjh.eyehelp.ui.theme.Neutral900
import com.qjh.eyehelp.ui.theme.White

/**
 * 护眼资讯列表：缩略图 + 标题 + 摘要的文章列表。
 * 只负责渲染，文章数据由 ArticleListViewModel 提供，点击后由 Activity 打开详情。
 */
@Composable
fun ArticleScreen(
    articles: List<Article>,
    onBack: () -> Unit,
    onArticleClick: (Article) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Neutral50),
    ) {
        EyeHelpBackTopBar(
            title = stringResource(R.string.txt_eyeHelpArticle),
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                horizontal = EyeHelpSpacing.md,
                vertical = EyeHelpSpacing.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(EyeHelpSpacing.sm),
        ) {
            items(articles, key = { it.remoteId }) { article ->
                ArticleItem(article = article, onClick = { onArticleClick(article) })
            }
        }
    }
}

/** 文章行：缩略图 + 标题 + 摘要 */
@Composable
private fun ArticleItem(article: Article, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = EyeHelpShapes.medium,
        color = White,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(EyeHelpSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(article.imageId),
                contentDescription = stringResource(R.string.cd_articleImg),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 110.dp, height = 90.dp)
                    .clip(EyeHelpShapes.small),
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
                Spacer(modifier = Modifier.height(EyeHelpSpacing.sm))
                Text(
                    text = article.abstract,
                    style = MaterialTheme.typography.bodySmall,
                    color = Neutral400,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
