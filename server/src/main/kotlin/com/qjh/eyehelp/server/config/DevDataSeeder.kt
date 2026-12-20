package com.qjh.eyehelp.server.config

import com.qjh.eyehelp.server.domain.appointment.Appointment
import com.qjh.eyehelp.server.domain.appointment.AppointmentRepository
import com.qjh.eyehelp.server.domain.appointment.AppointmentStatus
import com.qjh.eyehelp.server.domain.assessment.HealthAssessment
import com.qjh.eyehelp.server.domain.assessment.HealthAssessmentRepository
import com.qjh.eyehelp.server.domain.clockin.ClockInRecord
import com.qjh.eyehelp.server.domain.clockin.ClockInRecordRepository
import com.qjh.eyehelp.server.domain.clockin.ClockInTask
import com.qjh.eyehelp.server.domain.clockin.ClockInTaskRepository
import com.qjh.eyehelp.server.domain.feedback.Feedback
import com.qjh.eyehelp.server.domain.feedback.FeedbackRepository
import com.qjh.eyehelp.server.domain.content.Article
import com.qjh.eyehelp.server.domain.content.ArticleRepository
import com.qjh.eyehelp.server.domain.content.Prescription
import com.qjh.eyehelp.server.domain.content.PrescriptionRepository
import com.qjh.eyehelp.server.domain.content.VisionStandard
import com.qjh.eyehelp.server.domain.content.VisionStandardRepository
import com.qjh.eyehelp.server.domain.content.VisionStandardTable
import com.qjh.eyehelp.server.domain.content.VisionStandardTableRepository
import com.qjh.eyehelp.server.domain.message.Message
import com.qjh.eyehelp.server.domain.message.MessageRepository
import com.qjh.eyehelp.server.domain.myopia.MyopiaPrediction
import com.qjh.eyehelp.server.domain.myopia.MyopiaPredictionRepository
import com.qjh.eyehelp.server.domain.user.Sex
import com.qjh.eyehelp.server.domain.user.User
import com.qjh.eyehelp.server.domain.user.UserRepository
import com.qjh.eyehelp.server.domain.vision.VisionRecord
import com.qjh.eyehelp.server.domain.vision.VisionRecordRepository
import com.qjh.eyehelp.server.domain.vision.VisionSource
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * dev 档演示数据：仅在对应表为空时写入，方便联调。
 * 生产环境不加载该 Profile。
 */
@Component
@Profile("dev")
class DevDataSeeder(
    private val userRepository: UserRepository,
    private val appointmentRepository: AppointmentRepository,
    private val visionRecordRepository: VisionRecordRepository,
    private val messageRepository: MessageRepository,
    private val clockInTaskRepository: ClockInTaskRepository,
    private val clockInRecordRepository: ClockInRecordRepository,
    private val healthAssessmentRepository: HealthAssessmentRepository,
    private val feedbackRepository: FeedbackRepository,
    private val myopiaPredictionRepository: MyopiaPredictionRepository,
    private val articleRepository: ArticleRepository,
    private val prescriptionRepository: PrescriptionRepository,
    private val visionStandardRepository: VisionStandardRepository,
    private val visionStandardTableRepository: VisionStandardTableRepository,
    private val objectMapper: ObjectMapper,
) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        seedUsersAndAppointments()
        seedContent()
        seedVisionStandardTables()
        seedUserBusinessData()
    }

    private fun seedUsersAndAppointments() {
        if (userRepository.count() > 0) {
            return
        }

        val users = userRepository.saveAll(
            listOf(
                User(phone = "13600000001", name = "张小三", age = 6, sex = Sex.MALE),
                User(phone = "15000000002", name = "李小四", age = 11, sex = Sex.FEMALE),
                User(phone = "15800000003", name = "王老五", age = 13, sex = Sex.MALE, status = "DISABLED"),
            ),
        )

        val now = Instant.now()
        val firstUserId = requireNotNull(users[0].id)
        val secondUserId = requireNotNull(users[1].id)
        val thirdUserId = requireNotNull(users[2].id)

        appointmentRepository.saveAll(
            listOf(
                Appointment(
                    userId = firstUserId,
                    location = "南京市鼓楼区",
                    hospital = "南京鼓楼医院",
                    physician = "张医生",
                    type = "视力检查",
                    contactNumber = "13600000001",
                    familyMember = "张小三",
                    scheduledAt = now.plus(1, ChronoUnit.DAYS),
                    status = AppointmentStatus.PENDING,
                ),
                Appointment(
                    userId = secondUserId,
                    location = "南京市秦淮区",
                    hospital = "江苏省中医院",
                    physician = "王医生",
                    type = "屈光筛查",
                    contactNumber = "15000000002",
                    familyMember = "李小四",
                    scheduledAt = now.plus(2, ChronoUnit.DAYS),
                    status = AppointmentStatus.CONFIRMED,
                ),
                Appointment(
                    userId = thirdUserId,
                    location = "南京市鼓楼区",
                    hospital = "江苏省人民医院",
                    physician = "李医生",
                    type = "视力检查",
                    contactNumber = "15800000003",
                    familyMember = "王老五",
                    scheduledAt = now.minus(3, ChronoUnit.DAYS),
                    status = AppointmentStatus.COMPLETED,
                ),
                Appointment(
                    userId = firstUserId,
                    location = "南京市鼓楼区",
                    hospital = "南京鼓楼医院",
                    physician = "张医生",
                    type = "复查",
                    contactNumber = "13600000001",
                    familyMember = "张小三",
                    scheduledAt = now.plus(5, ChronoUnit.DAYS),
                    status = AppointmentStatus.CANCELLED,
                    cancelReason = "时间冲突",
                ),
            ),
        )

        log.info("dev 档已写入演示数据：{} 个用户、4 条预约", users.size)
    }

    private fun seedContent() {
        if (articleRepository.count() > 0) {
            return
        }
        val now = Instant.now()
        articleRepository.saveAll(
            listOf(
                Article(
                    title = "近视防控的三个关键习惯",
                    summary = "保持用眼距离、每天户外活动 2 小时、每半年做一次视力检查。",
                    content = "近视一旦发生不可逆，儿童青少年阶段应以预防为主。第一，读写时保持一尺一拳一寸；" +
                        "第二，每天保证 2 小时以上户外活动，自然光照可延缓眼轴增长；" +
                        "第三，每半年到正规医疗机构做散瞳验光与眼轴测量，建立屈光发育档案。",
                    category = "科普",
                    status = "PUBLISHED",
                    publishedAt = now.minus(2, ChronoUnit.DAYS),
                ),
                Article(
                    title = "儿童视力发育时间表",
                    summary = "从出生到 12 岁，视力逐步发育至 1.0，家长应关注各阶段达标情况。",
                    content = "新生儿视力仅有光感，1 岁约 0.2，3 岁约 0.5，6 岁接近 1.0，12 岁视力发育基本完成。" +
                        "若发现孩子眯眼、歪头、频繁揉眼，应尽早就诊排查屈光不正与斜弱视。",
                    category = "科普",
                    status = "PUBLISHED",
                    publishedAt = now.minus(5, ChronoUnit.DAYS),
                ),
            ),
        )

        prescriptionRepository.saveAll(
            listOf(
                Prescription(
                    name = "杞菊地黄汤",
                    effect = "滋补肝肾、益精明目",
                    component = "枸杞子 10g、菊花 6g、熟地黄 12g、山茱萸 9g、山药 12g、茯苓 9g、泽泻 9g、牡丹皮 6g",
                    usage = "每日一剂，水煎分早晚两次温服",
                    dosage = "儿童酌减，遵医嘱",
                    fitPeople = "肝肾阴虚型视疲劳",
                    note = "需在中医师指导下使用，感冒期间停服",
                ),
                Prescription(
                    name = "明目地黄汤",
                    effect = "养血滋阴、平肝明目",
                    component = "熟地黄 12g、当归 9g、白芍 9g、川芎 6g、枸杞子 10g、菊花 6g",
                    usage = "每日一剂，水煎分两次温服",
                    dosage = "儿童酌减，遵医嘱",
                    fitPeople = "血虚肝旺型眼干眼涩",
                    note = "服药期间忌辛辣刺激食物",
                ),
            ),
        )

        visionStandardRepository.saveAll(
            listOf(
                VisionStandard(
                    type = "学龄前",
                    title = "3-6 岁儿童视力标准",
                    content = "3 岁裸眼视力不低于 0.5，4 岁不低于 0.6，5 岁不低于 0.8，6 岁应接近 1.0。",
                    sortOrder = 1,
                ),
                VisionStandard(
                    type = "学龄期",
                    title = "小学生视力标准",
                    content = "6 岁以上裸眼视力应达到 1.0 及以上；低于 0.8 建议及时到眼科检查。",
                    sortOrder = 2,
                ),
            ),
        )
        log.info("dev 档已写入内容演示数据：2 篇文章、2 条配伍、2 条视力标准")
    }

    /**
     * 视力标准页面的静态表格，行数据与客户端原有硬编码保持一致。
     */
    private fun seedVisionStandardTables() {
        if (visionStandardTableRepository.count() > 0) {
            return
        }
        visionStandardTableRepository.saveAll(
            listOf(
                newVisionStandardTable(
                    code = "VISION_DEVELOPMENT",
                    title = "0–6 Age Visual Development Standard",
                    headers = listOf("年龄", "视力标准(D)"),
                    rows = listOf(
                        listOf("1个月", "光感与手动"),
                        listOf("2个月", "0.01"),
                        listOf("3个月", "0.02"),
                        listOf("4个月", "0.04"),
                        listOf("6个月", "0.06-0.08"),
                        listOf("8个月", "0.1"),
                        listOf("10个月", "0.1-0.15"),
                        listOf("1周岁", "0.2-0.25"),
                        listOf("2周岁", "0.5"),
                        listOf("3周岁", "0.6"),
                        listOf("4周岁", "0.8"),
                        listOf("5周岁", "1.0"),
                        listOf("6周岁", "1.2"),
                    ),
                    sortOrder = 1,
                ),
                newVisionStandardTable(
                    code = "PHYSIOLOGICAL_DIOPTER",
                    title = "Physiological Diopter Development Standard",
                    headers = listOf("年龄", "生理屈光度(D)"),
                    rows = listOf(
                        listOf("4-5岁", "+2.10 - +2.20"),
                        listOf("6-7岁", "+1.75 - +2.00"),
                        listOf("8岁", "+1.50"),
                        listOf("9岁", "+1.25"),
                        listOf("10岁", "+1.00"),
                        listOf("11岁", "+0.75"),
                        listOf("12岁", "+0.50"),
                    ),
                    sortOrder = 2,
                ),
                newVisionStandardTable(
                    code = "OCULAR_AXIS",
                    title = "Mean of children's Ocular Axis Development",
                    headers = listOf("年龄", "年增长均值", "平均均值", "标准均值", "上限均值"),
                    rows = listOf(
                        listOf("1周岁内", "0.6mm", "9mm", "16.2mm", "无数据"),
                        listOf("1-2周岁", "0.6mm", "10.5mm", "17.7mm", "无数据"),
                        listOf("3-4周岁", "0.5mm", "11.5mm", "18.7mm", "20.5mm"),
                        listOf("5-6周岁", "0.4mm", "12.4mm", "19.6mm", "21.1mm"),
                        listOf("7-8周岁", "0.4mm", "13.1mm", "20.3mm", "21.5mm"),
                        listOf("9-10周岁", "0.4mm", "13.9mm", "21.1mm", "22.0mm"),
                        listOf("满11周岁", "0.3-0.4mm", "14.3mm", "21.6mm", "22.4mm"),
                        listOf("满12周岁", "0.3-0.4mm", "14.6mm", "22.0mm", "22.6mm"),
                        listOf("满13周岁", "0.3mm", "15.0mm", "22.4mm", "22.9mm"),
                        listOf("满14周岁", "0.3mm", "15.3mm", "22.7mm", "23.2mm"),
                        listOf("满15周岁", "0.2-0.3mm", "15.6mm", "23.0mm", "23.6mm"),
                        listOf("满16周岁", "0.2-0.3mm", "15.85mm", "23.3mm", "23.9mm"),
                        listOf("满17周岁", "0.2mm", "16.1mm", "23.5mm", "24.1mm"),
                        listOf("满18周岁", "0.2mm", "16.3mm", "23.7mm", "24.3mm"),
                        listOf("满19周岁", "0.1mm", "16.5mm", "23.8mm", "24.5mm"),
                        listOf("满20周岁", "停止", "16.6mm", "24.0mm", "*"),
                    ),
                    sortOrder = 3,
                ),
            ),
        )
        log.info("dev 档已写入视力标准表格：3 张")
    }

    private fun newVisionStandardTable(
        code: String,
        title: String,
        headers: List<String>,
        rows: List<List<String>>,
        sortOrder: Int,
    ): VisionStandardTable =
        VisionStandardTable(
            code = code,
            title = title,
            headers = objectMapper.writeValueAsString(headers),
            rows = objectMapper.writeValueAsString(rows),
            sortOrder = sortOrder,
        )

    private fun seedUserBusinessData() {
        val user = userRepository.findAll().firstOrNull() ?: return
        val userId = requireNotNull(user.id)
        val now = Instant.now()

        if (visionRecordRepository.count() == 0L) {
            visionRecordRepository.saveAll(
                listOf(
                    VisionRecord(
                        userId = userId,
                        measuredAt = now.minus(1, ChronoUnit.DAYS),
                        visualAcuityLeft = 0.8,
                        visualAcuityRight = 0.9,
                        correctedVisionLeft = 1.0,
                        correctedVisionRight = 1.0,
                        axialLengthLeft = 23.6,
                        axialLengthRight = 23.5,
                        intraocularPressureLeft = 15.2,
                        intraocularPressureRight = 15.6,
                        source = VisionSource.MANUAL,
                        note = "近期用眼时间偏长",
                    ),
                    VisionRecord(
                        userId = userId,
                        measuredAt = now.minus(8, ChronoUnit.DAYS),
                        visualAcuityLeft = 0.9,
                        visualAcuityRight = 1.0,
                        axialLengthLeft = 23.4,
                        axialLengthRight = 23.4,
                        source = VisionSource.CLINIC,
                        note = "社区医院筛查",
                    ),
                    VisionRecord(
                        userId = userId,
                        measuredAt = now.minus(30, ChronoUnit.DAYS),
                        visualAcuityLeft = 1.0,
                        visualAcuityRight = 1.0,
                        axialLengthLeft = 23.2,
                        axialLengthRight = 23.3,
                        source = VisionSource.CLINIC,
                    ),
                ),
            )
        }

        if (messageRepository.count() == 0L) {
            messageRepository.saveAll(
                listOf(
                    Message(
                        userId = userId,
                        type = "APPOINTMENT",
                        title = "预约提醒",
                        content = "您预约的南京鼓楼医院视力检查将于明天上午进行，请提前 10 分钟到达。",
                        isRead = false,
                        createdAt = now.minus(3, ChronoUnit.HOURS),
                    ),
                    Message(
                        userId = userId,
                        type = "ARTICLE",
                        title = "本周护眼小知识",
                        content = "连续近距离用眼 40 分钟，请远眺 10 分钟，让眼睛得到放松。",
                        isRead = false,
                        createdAt = now.minus(2, ChronoUnit.DAYS),
                    ),
                    Message(
                        userId = userId,
                        type = "SYSTEM",
                        title = "账号开通成功",
                        content = "欢迎使用青少年智能视力防控系统，建议先完善孩子的视力档案。",
                        isRead = true,
                        readAt = now.minus(6, ChronoUnit.DAYS),
                        createdAt = now.minus(7, ChronoUnit.DAYS),
                    ),
                ),
            )
        }
        if (clockInTaskRepository.count() == 0L) {
            val tasks = clockInTaskRepository.saveAll(
                listOf(
                    ClockInTask(
                        userId = userId,
                        title = "揉拍疗法",
                        description = "仰卧位：开天门、推坎宫、揉太阳，配合点揉攒竹、鱼腰、丝竹空与印堂。",
                        targetMinutes = 10,
                        reminderTime = "20:00",
                    ),
                    ClockInTask(
                        userId = userId,
                        title = "眺望远方",
                        description = "选择视野开阔处凝视远方，坚持 3-5 分钟，放松睫状肌。",
                        targetMinutes = 5,
                        reminderTime = "16:00",
                    ),
                ),
            )
            clockInRecordRepository.save(
                ClockInRecord(
                    taskId = requireNotNull(tasks[0].id),
                    userId = userId,
                    durationMinutes = 10,
                    completedAt = now.minus(2, ChronoUnit.HOURS),
                    note = "完成一组眼周按摩",
                ),
            )
        }
        if (healthAssessmentRepository.count() == 0L) {
            healthAssessmentRepository.save(
                HealthAssessment(
                    userId = userId,
                    score = 80,
                    level = "优",
                    answers = "0,2,5,7,9,10,12,14,15,17,18,19",
                    createdAt = now.minus(1, ChronoUnit.DAYS),
                ),
            )
        }
        if (feedbackRepository.count() == 0L) {
            feedbackRepository.saveAll(
                listOf(
                    Feedback(
                        userId = userId,
                        type = "SUGGESTION",
                        content = "希望增加每日用眼时长提醒。",
                        createdAt = now.minus(2, ChronoUnit.DAYS),
                    ),
                    Feedback(
                        userId = userId,
                        type = "COMPLAINT",
                        content = "预约后状态更新不够及时。",
                        createdAt = now.minus(1, ChronoUnit.DAYS),
                    ),
                ),
            )
        }
        if (myopiaPredictionRepository.count() == 0L) {
            val annual = 45
            myopiaPredictionRepository.save(
                MyopiaPrediction(
                    userId = userId,
                    initialAge = 6,
                    initialDegree = 300,
                    intervention = "COMPREHENSIVE",
                    habitLevel = "GOOD",
                    annualProgression = annual,
                    predictedDegreeNextYear = 300 + annual,
                    predictedDegreeAt18 = 300 + annual * 12,
                    riskLevel = "高",
                    baselineSeries = (6..18).joinToString(",") { (300 + 75 * (it - 6)).toString() },
                    predictedSeries = (6..18).joinToString(",") { (300 + annual * (it - 6)).toString() },
                    createdAt = now.minus(4, ChronoUnit.DAYS),
                ),
            )
        }
        log.info("dev 档已写入用户业务演示数据：视力记录、消息、打卡任务、健康自评、反馈与近视预测（用户 {}）", userId)
    }
}
