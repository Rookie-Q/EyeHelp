package com.qjh.eyehelp.server.content

import com.qjh.eyehelp.server.common.ApiResponse
import com.qjh.eyehelp.server.common.NotFoundException
import com.qjh.eyehelp.server.domain.content.Article
import com.qjh.eyehelp.server.domain.content.ArticleRepository
import com.qjh.eyehelp.server.domain.content.Prescription
import com.qjh.eyehelp.server.domain.content.PrescriptionRepository
import com.qjh.eyehelp.server.domain.content.VisionStandard
import com.qjh.eyehelp.server.domain.content.VisionStandardRepository
import com.qjh.eyehelp.server.domain.content.VisionStandardTable
import com.qjh.eyehelp.server.domain.content.VisionStandardTableRepository
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.time.Instant

data class ArticleSummary(
    val id: Long,
    val title: String,
    val summary: String,
    val coverUrl: String?,
    val publishedAt: Instant?,
)

data class ArticleDetail(
    val id: Long,
    val title: String,
    val category: String?,
    val summary: String,
    val content: String,
    val coverUrl: String?,
    val publishedAt: Instant?,
)

data class PrescriptionView(
    val id: Long,
    val name: String,
    val function: String,
    val component: String,
    val usage: String,
    val dosage: String?,
    val fitPeople: String?,
    val note: String?,
)

data class VisionStandardView(
    val id: Long,
    val type: String,
    val title: String,
    val content: String,
)

data class VisionStandardTableView(
    val code: String,
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

/**
 * 内容类接口对游客开放（SecurityConfig 已放行 content 路径）。
 */
@RestController
@RequestMapping("/api/v1/content")
@Transactional(readOnly = true)
class ContentController(
    private val articleRepository: ArticleRepository,
    private val prescriptionRepository: PrescriptionRepository,
    private val visionStandardRepository: VisionStandardRepository,
    private val visionStandardTableRepository: VisionStandardTableRepository,
    private val objectMapper: ObjectMapper,
) {

    @GetMapping("/articles")
    fun articles(): ApiResponse<List<ArticleSummary>> =
        ApiResponse.ok(
            articleRepository.findByStatusOrderByPublishedAtDesc("PUBLISHED").map { it.toSummary() },
        )

    @GetMapping("/articles/{id}")
    fun article(@PathVariable id: Long): ApiResponse<ArticleDetail> {
        val article = articleRepository.findById(id)
            .filter { it.status == "PUBLISHED" }
            .orElseThrow { NotFoundException("文章不存在") }
        return ApiResponse.ok(article.toDetail())
    }

    @GetMapping("/prescriptions")
    fun prescriptions(): ApiResponse<List<PrescriptionView>> =
        ApiResponse.ok(prescriptionRepository.findAllByOrderByIdAsc().map { it.toView() })

    @GetMapping("/vision-standards")
    fun visionStandards(): ApiResponse<List<VisionStandardView>> =
        ApiResponse.ok(visionStandardRepository.findAllByOrderBySortOrderAscIdAsc().map { it.toView() })

    @GetMapping("/vision-standard-tables")
    fun visionStandardTables(): ApiResponse<List<VisionStandardTableView>> =
        ApiResponse.ok(visionStandardTableRepository.findAllByOrderBySortOrderAscIdAsc().map { it.toView() })

    private fun Article.toSummary(): ArticleSummary =
        ArticleSummary(
            id = requireNotNull(id),
            title = title,
            summary = summary,
            coverUrl = coverUrl,
            publishedAt = publishedAt,
        )

    private fun Article.toDetail(): ArticleDetail =
        ArticleDetail(
            id = requireNotNull(id),
            title = title,
            category = category,
            summary = summary,
            content = content,
            coverUrl = coverUrl,
            publishedAt = publishedAt,
        )

    private fun Prescription.toView(): PrescriptionView =
        PrescriptionView(
            id = requireNotNull(id),
            name = name,
            function = effect,
            component = component,
            usage = usage,
            dosage = dosage,
            fitPeople = fitPeople,
            note = note,
        )

    private fun VisionStandard.toView(): VisionStandardView =
        VisionStandardView(
            id = requireNotNull(id),
            type = type,
            title = title,
            content = content,
        )

    private fun VisionStandardTable.toView(): VisionStandardTableView =
        VisionStandardTableView(
            code = code,
            title = title,
            headers = objectMapper.readValue(headers, STRING_LIST_TYPE),
            rows = objectMapper.readValue(rows, STRING_MATRIX_TYPE),
        )

    private companion object {
        val STRING_LIST_TYPE = object : TypeReference<List<String>>() {}
        val STRING_MATRIX_TYPE = object : TypeReference<List<List<String>>>() {}
    }
}
