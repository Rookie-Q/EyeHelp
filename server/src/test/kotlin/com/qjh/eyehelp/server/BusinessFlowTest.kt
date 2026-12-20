package com.qjh.eyehelp.server

import com.jayway.jsonpath.JsonPath
import com.jayway.jsonpath.PathNotFoundException
import com.qjh.eyehelp.server.domain.content.Article
import com.qjh.eyehelp.server.domain.content.ArticleRepository
import com.qjh.eyehelp.server.domain.content.VisionStandardTable
import com.qjh.eyehelp.server.domain.content.VisionStandardTableRepository
import com.qjh.eyehelp.server.domain.message.Message
import com.qjh.eyehelp.server.domain.message.MessageRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import kotlin.random.Random

/**
 * 用户侧业务接口：视力记录、预约、消息、反馈、内容查询。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class BusinessFlowTest {

    @Value("\${local.server.port}")
    private var port: Int = 0

    @Autowired
    private lateinit var messageRepository: MessageRepository

    @Autowired
    private lateinit var articleRepository: ArticleRepository

    @Autowired
    private lateinit var visionStandardTableRepository: VisionStandardTableRepository

    private val http: HttpClient = HttpClient.newHttpClient()

    @Test
    fun `vision records use keyset pagination and enforce ownership`() {
        val token = registerUser()
        val otherToken = registerUser()

        assertEquals(401, get("/api/v1/vision-records").statusCode())

        val first = createVisionRecord(token, "2026-12-01T08:00:00Z", 0.8, 0.9)
        assertEquals(201, first.statusCode())
        createVisionRecord(token, "2026-11-01T08:00:00Z", 1.0, 1.0)
        createVisionRecord(token, "2026-12-10T08:00:00Z", 0.6, 0.7)

        val pageOne = get("/api/v1/vision-records?limit=2", token)
        assertEquals(200, pageOne.statusCode())
        assertEquals("2", read(pageOne.body(), "$.data.items.length()"))
        assertEquals("2026-12-10T08:00:00Z", read(pageOne.body(), "$.data.items[0].measuredAt"))
        val cursor = requireNotNull(read(pageOne.body(), "$.data.nextCursor"))

        val pageTwo = get("/api/v1/vision-records?limit=2&cursor=$cursor", token)
        assertEquals(200, pageTwo.statusCode())
        assertEquals("1", read(pageTwo.body(), "$.data.items.length()"))
        assertEquals("2026-11-01T08:00:00Z", read(pageTwo.body(), "$.data.items[0].measuredAt"))
        assertNull(read(pageTwo.body(), "$.data.nextCursor"))

        // 他人只能看到自己的记录
        val otherList = get("/api/v1/vision-records", otherToken)
        assertEquals(200, otherList.statusCode())
        assertEquals("0", read(otherList.body(), "$.data.items.length()"))

        val invalidCursor = get("/api/v1/vision-records?cursor=bad", token)
        assertEquals(400, invalidCursor.statusCode())
    }

    @Test
    fun `appointment creation is idempotent and can be cancelled`() {
        val token = registerUser()
        val otherToken = registerUser()
        val key = "11111111-2222-3333-4444-555555555555"

        val created = post("/api/v1/appointments", appointmentBody(), token, "Idempotency-Key" to key)
        assertEquals(201, created.statusCode())
        val appointmentId = requireNotNull(read(created.body(), "$.data.id"))
        assertEquals("PENDING", read(created.body(), "$.data.status"))

        val duplicated = post("/api/v1/appointments", appointmentBody(), token, "Idempotency-Key" to key)
        assertEquals(201, duplicated.statusCode())
        assertEquals(appointmentId, read(duplicated.body(), "$.data.id"))

        val pending = get("/api/v1/appointments?status=PENDING", token)
        assertEquals(200, pending.statusCode())
        assertEquals("1", read(pending.body(), "$.data.length()"))

        // 不能取消他人预约
        val forbidden = post("/api/v1/appointments/$appointmentId/cancel", "{}", otherToken)
        assertEquals(404, forbidden.statusCode())

        val cancelled = post("/api/v1/appointments/$appointmentId/cancel", "{}", token)
        assertEquals(200, cancelled.statusCode())
        assertEquals("CANCELLED", read(cancelled.body(), "$.data.status"))

        val cancelledAgain = post("/api/v1/appointments/$appointmentId/cancel", "{}", token)
        assertEquals(200, cancelledAgain.statusCode())
        assertEquals("CANCELLED", read(cancelledAgain.body(), "$.data.status"))

        val pendingAfter = get("/api/v1/appointments?status=PENDING", token)
        assertEquals("0", read(pendingAfter.body(), "$.data.length()"))

        // 非本人预约取消返回 404
        val missing = post("/api/v1/appointments/999999/cancel", "{}", token)
        assertEquals(404, missing.statusCode())
    }

    @Test
    fun `messages can be listed and marked as read`() {
        val token = registerUser()
        val userId = requireNotNull(read(get("/api/v1/me", token).body(), "$.data.id")).toLong()
        val message = messageRepository.save(
            Message(userId = userId, type = "SYSTEM", title = "测试消息", content = "用于验证消息列表与已读"),
        )
        val messageId = requireNotNull(message.id)

        val list = get("/api/v1/messages", token)
        assertEquals(200, list.statusCode())
        assertEquals("1", read(list.body(), "$.data.items.length()"))
        assertEquals("false", read(list.body(), "$.data.items[0].read"))

        val readMessage = request("/api/v1/messages/$messageId/read", "PATCH", "{}", token)
        assertEquals(200, readMessage.statusCode())
        assertEquals("true", read(readMessage.body(), "$.data.read"))

        val missing = request("/api/v1/messages/999999/read", "PATCH", "{}", token)
        assertEquals(404, missing.statusCode())

        val invalidRead = request("/api/v1/messages/abc/read", "PATCH", "{}", token)
        assertEquals(400, invalidRead.statusCode())
    }

    @Test
    fun `feedback can be submitted and content is public`() {
        val token = registerUser()

        val feedback = post(
            "/api/v1/feedback",
            """{"type":"SUGGESTION","content":"希望增加用眼提醒功能"}""",
            token,
        )
        assertEquals(201, feedback.statusCode())
        assertEquals("OPEN", read(feedback.body(), "$.data.status"))

        val tooShort = post("/api/v1/feedback", """{"type":"COMPLAINT","content":"短"}""", token)
        assertEquals(400, tooShort.statusCode())

        listOf("/articles", "/prescriptions", "/vision-standards").forEach { path ->
            val response = get("/api/v1/content$path")
            assertEquals(200, response.statusCode())
            assertEquals("true", read(response.body(), "$.success"))
        }

        val article = articleRepository.save(
            Article(
                title = "接口测试文章",
                summary = "摘要",
                content = "正文内容",
                category = "测试",
                status = "PUBLISHED",
                publishedAt = Instant.now(),
            ),
        )
        val articleId = requireNotNull(article.id)
        val detail = get("/api/v1/content/articles/$articleId")
        assertEquals(200, detail.statusCode())
        assertEquals("正文内容", read(detail.body(), "$.data.content"))
        assertEquals(404, get("/api/v1/content/articles/999999").statusCode())
    }

    @Test
    fun `vision standard tables expose parsed headers and rows`() {
        visionStandardTableRepository.deleteAll()
        visionStandardTableRepository.save(
            VisionStandardTable(
                code = "TEST_TABLE",
                title = "测试表格",
                headers = """["年龄","视力标准(D)"]""",
                rows = """[["1个月","光感与手动"],["2个月","0.01"]]""",
                sortOrder = 1,
            ),
        )

        // 游客可访问
        val response = get("/api/v1/content/vision-standard-tables")
        assertEquals(200, response.statusCode())
        assertEquals("1", read(response.body(), "$.data.length()"))
        assertEquals("TEST_TABLE", read(response.body(), "$.data[0].code"))
        assertEquals("2", read(response.body(), "$.data[0].headers.length()"))
        assertEquals("视力标准(D)", read(response.body(), "$.data[0].headers[1]"))
        assertEquals("2", read(response.body(), "$.data[0].rows.length()"))
        assertEquals("1个月", read(response.body(), "$.data[0].rows[0][0]"))
        assertEquals("0.01", read(response.body(), "$.data[0].rows[1][1]"))
    }

    @Test
    fun `clock-in tasks can be created, completed and removed`() {
        val token = registerUser()
        val otherToken = registerUser()

        val created = post(
            "/api/v1/clock-in/tasks",
            """{"title":"远眺放松","description":"看远处 5 分钟","targetMinutes":5}""",
            token,
        )
        assertEquals(201, created.statusCode())
        val taskId = requireNotNull(read(created.body(), "$.data.id"))
        assertEquals("5", read(created.body(), "$.data.targetMinutes"))

        val tasks = get("/api/v1/clock-in/tasks", token)
        assertEquals(200, tasks.statusCode())
        assertEquals("1", read(tasks.body(), "$.data.length()"))

        val clocked = post("/api/v1/clock-in/tasks/$taskId/records", "{}", token)
        assertEquals(201, clocked.statusCode())
        assertEquals("5", read(clocked.body(), "$.data.durationMinutes"))
        assertEquals("远眺放松", read(clocked.body(), "$.data.taskTitle"))

        val from = Instant.now().minusSeconds(3600).toString()
        val to = Instant.now().plusSeconds(3600).toString()
        val records = get("/api/v1/clock-in/records?from=$from&to=$to", token)
        assertEquals(200, records.statusCode())
        assertEquals("1", read(records.body(), "$.data.length()"))

        // 他人不能给该任务打卡
        val forbidden = post("/api/v1/clock-in/tasks/$taskId/records", "{}", otherToken)
        assertEquals(404, forbidden.statusCode())

        val deleted = request("/api/v1/clock-in/tasks/$taskId", "DELETE", null, token)
        assertEquals(200, deleted.statusCode())
        assertEquals("0", read(get("/api/v1/clock-in/tasks", token).body(), "$.data.length()"))
        assertEquals(404, post("/api/v1/clock-in/tasks/$taskId/records", "{}", token).statusCode())
    }

    @Test
    fun `health assessment is scored on the server and reusable`() {
        val token = registerUser()
        val otherToken = registerUser()

        val noAssessment = get("/api/v1/health-assessment/latest", otherToken)
        assertEquals(200, noAssessment.statusCode())
        assertEquals("false", read(noAssessment.body(), "$.data.assessed"))

        val answers = (0 until 20).joinToString(",") { index ->
            """{"questionIndex":$index,"yes":${index % 2 == 0}}"""
        }
        val submitted = post(
            "/api/v1/health-assessment",
            """{"answers":[$answers]}""",
            token,
        )
        assertEquals(201, submitted.statusCode())
        // 10 个“是” × 5 = 50 分，等级为良
        assertEquals("50", read(submitted.body(), "$.data.score"))
        assertEquals("良", read(submitted.body(), "$.data.level"))

        val latest = get("/api/v1/health-assessment/latest", token)
        assertEquals(200, latest.statusCode())
        assertEquals("true", read(latest.body(), "$.data.assessed"))
        assertEquals("50", read(latest.body(), "$.data.score"))

        val empty = post("/api/v1/health-assessment", """{"answers":[]}""", token)
        assertEquals(400, empty.statusCode())
    }

    @Test
    fun `myopia prediction is calculated on the server`() {
        val token = registerUser()
        val otherToken = registerUser()

        val none = get("/api/v1/myopia-predictions/latest", otherToken)
        assertEquals(200, none.statusCode())
        assertEquals("false", read(none.body(), "$.data.predicted"))

        val submitted = post(
            "/api/v1/myopia-predictions",
            """{"initialAge":10,"initialDegree":300,"intervention":"COMPREHENSIVE","habitLevel":"GOOD"}""",
            token,
        )
        assertEquals(201, submitted.statusCode())
        // 300 度以上基准年增长 75，综合防控系数 0.6，习惯良 1.0，四舍五入到 5 => 45
        assertEquals("45", read(submitted.body(), "$.data.annualProgression"))
        assertEquals("345", read(submitted.body(), "$.data.predictedDegreeNextYear"))
        assertEquals("660", read(submitted.body(), "$.data.predictedDegreeAt18"))
        assertEquals("高", read(submitted.body(), "$.data.riskLevel"))
        assertEquals("13", read(submitted.body(), "$.data.ages.length()"))
        // 6-9 岁尚未近视，保持初始度数；18 岁为 300 + 45 × 8
        assertEquals("300", read(submitted.body(), "$.data.predictedSeries[0]"))
        assertEquals("660", read(submitted.body(), "$.data.predictedSeries[12]"))
        // 基准曲线按无干预年增长 75 计算
        assertEquals("900", read(submitted.body(), "$.data.baselineSeries[12]"))

        val latest = get("/api/v1/myopia-predictions/latest", token)
        assertEquals(200, latest.statusCode())
        assertEquals("true", read(latest.body(), "$.data.predicted"))
        assertEquals("45", read(latest.body(), "$.data.prediction.annualProgression"))

        // 他人看不到该记录
        val otherLatest = get("/api/v1/myopia-predictions/latest", otherToken)
        assertEquals("false", read(otherLatest.body(), "$.data.predicted"))

        // 年龄与度数越界返回 400
        val invalidAge = post(
            "/api/v1/myopia-predictions",
            """{"initialAge":5,"initialDegree":300,"intervention":"COMPREHENSIVE","habitLevel":"GOOD"}""",
            token,
        )
        assertEquals(400, invalidAge.statusCode())
        val invalidDegree = post(
            "/api/v1/myopia-predictions",
            """{"initialAge":10,"initialDegree":1200,"intervention":"COMPREHENSIVE","habitLevel":"GOOD"}""",
            token,
        )
        assertEquals(400, invalidDegree.statusCode())
    }

    @Test
    fun `profile can be read and updated`() {
        val token = registerUser()

        val me = get("/api/v1/me", token)
        assertEquals(200, me.statusCode())
        assertEquals("业务测试", read(me.body(), "$.data.name"))

        val updated = request(
            "/api/v1/me",
            "PATCH",
            """{"name":"新名字","age":10,"sex":"MALE"}""",
            token,
        )
        assertEquals(200, updated.statusCode())
        assertEquals("新名字", read(updated.body(), "$.data.name"))
        assertEquals("10", read(updated.body(), "$.data.age"))
        assertEquals("MALE", read(updated.body(), "$.data.sex"))

        val latest = get("/api/v1/me", token)
        assertEquals("新名字", read(latest.body(), "$.data.name"))

        // 年龄越界返回 400
        val invalid = request("/api/v1/me", "PATCH", """{"age":200}""", token)
        assertEquals(400, invalid.statusCode())
    }

    @Test
    fun `avatar upload stores file and exposes it publicly`() {
        val token = registerUser()
        val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

        val upload = uploadAvatar(png, "avatar.png", "image/png", token)
        assertEquals(200, upload.statusCode())
        val avatarUrl = requireNotNull(read(upload.body(), "$.data.avatarUrl"))
        assertTrue(avatarUrl.startsWith("/api/v1/files/avatars/"))

        // 再次读取 /me 应返回同一个头像地址
        val me = get("/api/v1/me", token)
        assertEquals(avatarUrl, read(me.body(), "$.data.avatarUrl"))

        // 头像文件无需登录即可读取
        val file = get(avatarUrl)
        assertEquals(200, file.statusCode())
        assertEquals("image/png", file.headers().firstValue("Content-Type").orElse(""))

        // 非图片类型被拒绝
        val invalidType = uploadAvatar("hello".toByteArray(), "note.txt", "text/plain", token)
        assertEquals(400, invalidType.statusCode())

        // 匿名上传需要登录
        val anonymous = uploadAvatar(png, "avatar.png", "image/png", null)
        assertEquals(401, anonymous.statusCode())

        // 不存在的文件返回 404
        assertEquals(
            404,
            get("/api/v1/files/avatars/1-00000000-0000-0000-0000-000000000000.png").statusCode(),
        )
    }

    @Test
    fun `admin can advance appointments and reply feedback`() {
        val token = registerUser()
        val adminToken = adminToken()

        val created = post("/api/v1/appointments", appointmentBody(), token)
        assertEquals(201, created.statusCode())
        val appointmentId = requireNotNull(read(created.body(), "$.data.id"))

        val confirmed = request(
            "/api/v1/admin/appointments/$appointmentId/status",
            "PATCH",
            """{"status":"CONFIRMED"}""",
            adminToken,
        )
        assertEquals(200, confirmed.statusCode())
        assertEquals("CONFIRMED", read(confirmed.body(), "$.data.status"))

        val completed = request(
            "/api/v1/admin/appointments/$appointmentId/status",
            "PATCH",
            """{"status":"COMPLETED"}""",
            adminToken,
        )
        assertEquals(200, completed.statusCode())
        assertEquals("COMPLETED", read(completed.body(), "$.data.status"))

        // 已完成的预约不能再次流转
        val invalid = request(
            "/api/v1/admin/appointments/$appointmentId/status",
            "PATCH",
            """{"status":"CANCELLED","cancelReason":"重复操作"}""",
            adminToken,
        )
        assertEquals(400, invalid.statusCode())

        val missing = request(
            "/api/v1/admin/appointments/99999999/status",
            "PATCH",
            """{"status":"CONFIRMED"}""",
            adminToken,
        )
        assertEquals(404, missing.statusCode())

        val feedback = post(
            "/api/v1/feedback",
            """{"type":"SUGGESTION","content":"管理端联调反馈内容"}""",
            token,
        )
        assertEquals(201, feedback.statusCode())
        val feedbackId = requireNotNull(read(feedback.body(), "$.data.id"))

        val openList = get("/api/v1/admin/feedback?status=OPEN&size=50", adminToken)
        assertEquals(200, openList.statusCode())

        val replied = post(
            "/api/v1/admin/feedback/$feedbackId/reply",
            """{"reply":"已收到，我们会尽快处理。"}""",
            adminToken,
        )
        assertEquals(200, replied.statusCode())
        assertEquals("REPLIED", read(replied.body(), "$.data.status"))
        assertEquals("已收到，我们会尽快处理。", read(replied.body(), "$.data.reply"))

        val myFeedback = get("/api/v1/feedback", token)
        assertEquals(200, myFeedback.statusCode())
        assertEquals("REPLIED", read(myFeedback.body(), "$.data[0].status"))
        assertEquals("已收到，我们会尽快处理。", read(myFeedback.body(), "$.data[0].reply"))

        val otherFeedback = get("/api/v1/feedback", registerUser())
        assertEquals(200, otherFeedback.statusCode())
        assertEquals("0", read(otherFeedback.body(), "$.data.length()"))

        val missingFeedback = post(
            "/api/v1/admin/feedback/99999999/reply",
            """{"reply":"无效反馈"}""",
            adminToken,
        )
        assertEquals(404, missingFeedback.statusCode())

        val dashboard = get("/api/v1/admin/dashboard", adminToken)
        assertEquals(200, dashboard.statusCode())
        requireNotNull(read(dashboard.body(), "$.data.userCount"))
        requireNotNull(read(dashboard.body(), "$.data.pendingAppointments"))
        requireNotNull(read(dashboard.body(), "$.data.todayVisionRecords"))
        requireNotNull(read(dashboard.body(), "$.data.openFeedback"))
        requireNotNull(read(dashboard.body(), "$.data.recentAppointments.length()"))
        assertEquals(401, get("/api/v1/admin/dashboard").statusCode())
    }

    private fun adminToken(): String {
        val response = post(
            "/api/v1/admin/auth/login",
            """{"username":"admin","password":"test-admin-password"}""",
        )
        assertEquals(200, response.statusCode())
        return requireNotNull(read(response.body(), "$.data.accessToken"))
    }

    private fun registerUser(): String {
        val phone = "137" + Random.nextLong(10_000_000L, 100_000_000L)
        val send = post("/api/v1/auth/sms/send", """{"phone":"$phone","purpose":"LOGIN"}""")
        val code = requireNotNull(read(send.body(), "$.data.debugCode"))
        val verify = post("/api/v1/auth/sms/verify", """{"phone":"$phone","code":"$code","purpose":"LOGIN"}""")
        val registrationToken = requireNotNull(read(verify.body(), "$.data.registrationToken"))
        val register = post(
            "/api/v1/auth/register",
            """{"registrationToken":"$registrationToken","name":"业务测试","age":9,"sex":"FEMALE"}""",
        )
        return requireNotNull(read(register.body(), "$.data.accessToken"))
    }

    private fun appointmentBody(): String =
        """
        {
          "location": "南京市鼓楼区",
          "hospital": "南京鼓楼医院",
          "physician": "张医生",
          "type": "视力检查",
          "contactNumber": "13700000000",
          "familyMember": "业务测试",
          "scheduledAt": "2027-01-05T02:00:00Z"
        }
        """.trimIndent()

    private fun createVisionRecord(
        token: String,
        measuredAt: String,
        left: Double,
        right: Double,
    ): HttpResponse<String> =
        post(
            "/api/v1/vision-records",
            """
            {"measuredAt":"$measuredAt","visualAcuityLeft":$left,"visualAcuityRight":$right,"source":"MANUAL"}
            """.trimIndent(),
            token,
        )

    private fun post(
        path: String,
        body: String,
        token: String? = null,
        header: Pair<String, String>? = null,
    ): HttpResponse<String> = request(path, "POST", body, token, header)

    /**
     * 手工拼装 multipart/form-data，避免为测试引入额外依赖。
     */
    private fun uploadAvatar(
        bytes: ByteArray,
        filename: String,
        contentType: String,
        token: String?,
    ): HttpResponse<String> {
        val boundary = "----EyeHelpTestBoundary"
        val head = "--$boundary\r\n" +
            "Content-Disposition: form-data; name=\"file\"; filename=\"$filename\"\r\n" +
            "Content-Type: $contentType\r\n\r\n"
        val tail = "\r\n--$boundary--\r\n"
        val body = head.toByteArray() + bytes + tail.toByteArray()

        val builder = HttpRequest.newBuilder(URI.create("http://localhost:$port/api/v1/me/avatar"))
            .header("Content-Type", "multipart/form-data; boundary=$boundary")
            .POST(HttpRequest.BodyPublishers.ofByteArray(body))
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun get(path: String, token: String? = null): HttpResponse<String> =
        request(path, "GET", null, token)

    private fun request(
        path: String,
        method: String,
        body: String?,
        token: String? = null,
        header: Pair<String, String>? = null,
    ): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI.create("http://localhost:$port$path"))
            .header("Content-Type", "application/json")
            .method(
                method,
                if (body == null) HttpRequest.BodyPublishers.noBody()
                else HttpRequest.BodyPublishers.ofString(body),
            )
        if (token != null) {
            builder.header("Authorization", "Bearer $token")
        }
        header?.let { builder.header(it.first, it.second) }
        return http.send(builder.build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun read(json: String, path: String): String? =
        try {
            JsonPath.read<Any>(json, path).toString()
        } catch (_: PathNotFoundException) {
            null
        }
}
