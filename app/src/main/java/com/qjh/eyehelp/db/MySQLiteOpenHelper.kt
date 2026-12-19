package com.qjh.eyehelp.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.qjh.eyehelp.R
import com.qjh.eyehelp.bean.*
import com.qjh.eyehelp.utils.DateTimeUtils
import com.qjh.eyehelp.utils.ImageUtils

/**
 * SQLite数据库使用类
 * @author qjh
 * @date 2022-01-01
 */
class MySQLiteOpenHelper(val context: Context, name: String, version: Int) :
    SQLiteOpenHelper(context, name, null, version) {

    // region Attributes

    // update
    private val createTableUser =
        "create table User (" +
                "id             integer     primary key autoincrement," +   // 用户编号
                "name           varchar(12)," +                             // 姓名
                "age            smallint," +                                // 年龄
                "sex            varchar(2)," +                              // 性别
                "phoneNumber    varchar(20) not null    unique," +          // 手机号码
                "password       varchar(18) not null," +                    // 密码
                "address        text," +                                    // 地址
                "createTime     datetime    not null);"                     // 创建时间

    // update
    private val messageList = ArrayList<Message>()
    private val createTableMessage =
        "create table Message (" +
                "id             integer     primary key autoincrement," +   // 消息编号
                "type           text        not null," +                    // 类型
                "title          text        not null," +                    // 标题
                "content        text        not null," +                    // 内容
                "state          varchar(6)  not null," +                    // 已读状态(read|unread)
                "senderId       integer     not null," +                    // 发送者
                "receiverId     integer     not null," +                    // 接收者
                "image          blob        not null," +                    // 消息图片
                "sendTime       datetime    not null," +                    // 发送时间
                "foreign key (senderId) references User(id) on delete cascade," +
                "foreign key (receiverId) references User(id) on delete cascade);"

//    private val createTableArticle =
//        "create table Article (" +
//                "id                 integer     primary key autoincrement," +   // 文章编号
//                "title              text        not null," +                    // 标题
//                "abstract           text," +                                    // 摘要
//                "keywords           text," +                                    // 关键词
//                "author             text        not null," +                    // 作者
//                "publicationTime    text        not null," +                    // 发布时间
//                "content            text        not null," +                    // 内容
//                "url                text);"                                     // 资源链接

    private val createTableVision =
        "create table Vision (" + // 用户视力信息
                "id                         integer     not null," + // 视力信息编号
                "userId                     integer     not null," + // 用户编号
                "visualAcuityLeft           float(2)    not null," + // 裸眼视力(D)-左眼
                "visualAcuityRight          float(2)    not null," + // 裸眼视力(D)-右眼
                "correctedVisionLeft        float(2)    not null," + // 矫正视力(D)-左眼
                "correctedVisionRight       float(2)    not null," + // 矫正视力(D)-右眼
                "axialLengthLeft            float(2)    not null," + // 眼轴长度(mm)-左眼
                "axialLengthRight           float(2)    not null," + // 眼轴长度(mm)-右眼
                "intraocularPressureLeft    float(2)    not null," + // 眼压(mmHg)-左眼
                "intraocularPressureRight   float(2)    not null," + // 眼压(mmHg)-右眼
                "createTime                 datetime    not null," + // 创建时间
                "primary key (id, userId)," +
                "foreign key (userId) references User(id) on delete cascade);"

    private val createTableHistoricalVision =
        "create table HistoricalVision (" + // 用户历史视力信息，包括近12个月的【裸眼视力】、【眼轴长度】
                "id             integer     not null," + // 视力信息编号
                "userId         integer     not null," + // 用户编号
                "type           text        not null," + // 数据类型：裸眼视力(VisualAcuity)或眼轴长度(AxialLength)
                "position       text        not null," + // 位置：左眼还是右眼
                "jan            float(2)    not null," + // 1月数据
                "feb            float(2)    not null," + // 2月数据
                "mar            float(2)    not null," + // 3月数据
                "apr            float(2)    not null," + // 4月数据
                "may            float(2)    not null," + // 5月数据
                "jun            float(2)    not null," + // 6月数据
                "jul            float(2)    not null," + // 7月数据
                "aug            float(2)    not null," + // 8月数据
                "sep            float(2)    not null," + // 9月数据
                "oct            float(2)    not null," + // 10月数据
                "nov            float(2)    not null," + // 11月数据
                "dec            float(2)    not null," + // 12月数据
                "createTime     datetime    not null," + // 创建时间
                "primary key (id, userId)," +
                "foreign key (userId) references User(id) on delete cascade);"

    private val createTablePrescription =
        "create table Prescription (" +
                "id             integer     primary key autoincrement," +
                "name           text        not null," +    // 处方名
                "function       text        not null," +    // 主治功能
                "component      text," +    // 处方组成
                "usage          text," +    // 用法
                "dosage         text," +    // 用量
                "fitPeople      text," +    // 适用人群
                "note           text," +    // 注意事项
                "createTime     datetime    not null);"

    // update
    private val createTableAppointment =
        "create table Appointment (" +
                "id             integer     primary key autoincrement," +
                "location       text        not null," + // 所在地区
                "hospital       text        not null," + // 预约门店
                "physician      text        not null," + // 预约医师
                "type           text        not null," + // 预约类型
                "contactNumber  text        not null," + // 联系电话
                "familyMember   text        not null," + // 家庭成员
                "note           text        not null," + // 备注
                "time           datetime    not null," + // 预约时间
                "state          text        not null," + // 受理状态
                "submitTime     datetime    not null);"  // 提交时间

    // update
    private val createTableFeedback =
        "create table Feedback (" +
                "id             integer     primary key autoincrement," +   // 反馈编号
                "userId         integer     not null," +    // 反馈者id
                "type           text        not null," +    // 反馈类型 suggestion|complaint
                "content        text        not null," +    // 反馈内容
                "submitTime     datetime    not null," +    // 反馈时间
                "foreign key (userId) references User(id) on delete cascade);"

    private val createTableVisionRecord =
        "create table VisionRecord (" +
                "id             integer     primary key autoincrement," +
                "name           text        not null," +
                "type           text        not null," +
                "itemName       text        not null," +
                "itemValue      text        not null," +
                "itemStandard   text        not null," +
                "itemProposal   text        not null," +
                "resources      text        not null," +
                "createTime     datetime    not null);"
    // endregion

    // region Functions
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(createTableUser)
        db.execSQL("insert into User(id, name, age, sex, phoneNumber, password, address, createTime) values(1, 'EyeHelp', -1, 'undefined', 'undefined', 'undefined', 'undefined', '2022-01-01 00:00:00')")
        db.execSQL("insert into User(id, name, age, sex, phoneNumber, password, address, createTime) values(2, '张小三', 6, '男', '13655176032', '123456', '江苏省南京市栖霞区仙林大道138号', '2022-01-01 00:00:00')")
        db.execSQL("insert into User(id, name, age, sex, phoneNumber, password, address, createTime) values(3, '李小四', 11, '女', '15006246299', '123456', '江苏省南京市栖霞区仙林大道138号', '2022-01-01 00:00:00')")
        db.execSQL("insert into User(id, name, age, sex, phoneNumber, password, address, createTime) values(4, '王老五', 13, '男', '15850537675', '123456', '江苏省南京市栖霞区仙林大道138号', '2022-01-01 00:00:00')")

        db.execSQL(createTableMessage)
        insertMessage(db)


        // db.execSQL(createTableArticle)

        db.execSQL(createTableVision)
        db.execSQL("insert into Vision(id, userId, visualAcuityLeft, visualAcuityRight, correctedVisionLeft, correctedVisionRight, axialLengthLeft, axialLengthRight, intraocularPressureLeft, intraocularPressureRight, createTime) values(1, 2, 2.60, 1.20, 4.70, 4.90, 24.87, 24.41, 14.22, 13.65, '2022-01-01 00:00:00')")
        db.execSQL("insert into Vision(id, userId, visualAcuityLeft, visualAcuityRight, correctedVisionLeft, correctedVisionRight, axialLengthLeft, axialLengthRight, intraocularPressureLeft, intraocularPressureRight, createTime) values(2, 3, 2.58, 1.28, 4.65, 5.10, 24.43, 24.26, 14.15, 14.12, '2022-01-01 00:00:00')")
        db.execSQL("insert into Vision(id, userId, visualAcuityLeft, visualAcuityRight, correctedVisionLeft, correctedVisionRight, axialLengthLeft, axialLengthRight, intraocularPressureLeft, intraocularPressureRight, createTime) values(3, 4, 2.56, 1.32, 4.81, 4.90, 24.75, 24.33, 13.84, 13.77, '2022-01-01 00:00:00')")

        db.execSQL(createTableHistoricalVision)
        db.execSQL("insert into HistoricalVision(id, userId, type, position, jan, feb, mar, apr, may, jun, jul, aug, sep, oct, nov, dec, createTime) values(1, 2, 'VisualAcuity', 'left', 2.05, 2.20, 2.25, 2.35, 2.35, 2.40, 2.40, 2.40, 2.50, 2.55, 2.55, 2.60, '2022-01-01 00:00:00')")
        db.execSQL("insert into HistoricalVision(id, userId, type, position, jan, feb, mar, apr, may, jun, jul, aug, sep, oct, nov, dec, createTime) values(2, 2, 'VisualAcuity', 'right', 2.55, 2.75, 2.76, 2.90, 2.95, 2.95, 3.05, 3.05, 3.10, 3.15, 3.20, 3.20, '2022-01-01 00:00:00')")
        db.execSQL("insert into HistoricalVision(id, userId, type, position, jan, feb, mar, apr, may, jun, jul, aug, sep, oct, nov, dec, createTime) values(3, 2, 'AxialLength', 'left', 23.89, 23.92, 23.94, 24.01, 24.05, 24.08, 24.08, 24.10, 24.12, 24.12, 24.13, 24.14, '2022-01-01 00:00:00')")
        db.execSQL("insert into HistoricalVision(id, userId, type, position, jan, feb, mar, apr, may, jun, jul, aug, sep, oct, nov, dec, createTime) values(4, 2, 'AxialLength', 'right', 24.12, 24.14, 24.17, 24.19, 24.20, 24.20, 24.24, 24.24, 24.29, 24.33, 24.37, 24.37, '2022-01-01 00:00:00')")

        db.execSQL(createTablePrescription)
        db.execSQL("insert into Prescription(id, name, function, component, usage, createTime) values(1, '加味定志丸', '过虑多思，因乱真而伤神志，能近怯远症，且兼见心悸气短，神疲体倦，舌苔淡白，脉细弱者。', '①远志200g；②葛蒲200g；③党参100g；④获神100g；⑤黄茂200g；⑥朱砂15g。', '研为细末炼蜜为丸如黄豆大，朱砂为衣，早晚各服10克，开水送下。', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('益气增视丸', '促进细胞免疫功能，抗炎、抗氧化、抗衰老作用，活血，对中枢神经系统有抗炎活性。', '', '', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('补阴壮阳汤', '能近怯远症，且兼见精神不振，腰膝酸冷，舌苔淡白，脉沉细无力。', '', '', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('加味补心汤', '久视伤血，能近怯远症，且兼心悸健忘，失眠多梦；口咽干燥，舌红少津，脉细数者。', '', '', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('加减舒肝明目汤', '肝气郁结，经络涩滞，则目之光华不能发越于远。能近怯远症，且兼见眉骨酸疼，头痛眼胀，干涩昏花，脉沉弦，或沉而无力者。', '', '', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('加减益气聪明汤', '能近怯远症，且兼见耳鸣失聪，头晕目眩，少气懒言，疲倦无力，口苦吸干，脉虚无力。', '', '', '2022-01-01 00:00:00')")
        db.execSQL("insert into Prescription(name, function, component, usage, createTime) values('加味补肾丸', '能近怯远症。眼目昏暗，时见黑花渐成内障者。', '', '', '2022-01-01 00:00:00')")

        db.execSQL(createTableAppointment)
        db.execSQL("insert into Appointment(id, location, hospital, physician, type, contactNumber, familyMember, note, time, state, submitTime) values(1, '江苏省 南京市 栖霞区', '南京市鼓楼医院', '张医生', '检查预约', '13655176032', '张小三', '无', '2023-08-08 08:00:00', 'processing', '2023-08-02 12:56:09')")
        db.execSQL("insert into Appointment(location, hospital, physician, type, contactNumber, familyMember, note, time, state, submitTime) values('江苏省 南京市 栖霞区', '江苏省中医院', '王医生', '训练预约', '13655176032', '张小三', '无', '2023-08-09 08:00:00', 'confirmed','2023-08-03 13:56:32')")
        db.execSQL("insert into Appointment(location, hospital, physician, type, contactNumber, familyMember, note, time, state, submitTime) values('江苏省 南京市 栖霞区', '江苏省人民医院', '李医生', '检查预约', '13655176032', '张小三', '无', '2023-08-10 08:00:00', 'cancelled','2023-08-04 20:05:57')")
        db.execSQL("insert into Appointment(location, hospital, physician, type, contactNumber, familyMember, note, time, state, submitTime) values('江苏省 南京市 栖霞区', '南京市鼓楼医院', '张医生', '检查预约', '13655176032', '张小三', '无', '2023-08-11 08:00:00', 'processing','2023-08-05 09:45:44')")

        db.execSQL(createTableFeedback)
        db.execSQL(createTableVisionRecord)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    // region User [update 2022-01-01]
    /**
     * 根据手机号返回用户
     * @param phoneNumber   手机号，调用前需保证不为空串
     * @return [User]       对应的用户，不存在则返回null
     */
    fun getUser(db: SQLiteDatabase, phoneNumber: String): User? {
        lateinit var user: User
        var find = false
        val cursor =
            db.rawQuery("select * from User where phoneNumber = '$phoneNumber'", null)
        if (cursor.moveToFirst()) {
            find = true
            val id = cursor.getInt(cursor.getColumnIndex("id"))
            val name = cursor.getString(cursor.getColumnIndex("name")).trim()
            val age = cursor.getInt(cursor.getColumnIndex("age"))
            val sex = cursor.getString(cursor.getColumnIndex("sex")).trim()
            val password = cursor.getString(cursor.getColumnIndex("password")).trim()
            val address = cursor.getString(cursor.getColumnIndex("address")).trim()
            val createTime = cursor.getString(cursor.getColumnIndex("createTime")).trim()
            user = User(id, name, age, sex, phoneNumber, password, address, createTime)
        }
        cursor.close()
        return if (find) user else null
    }

    /**
     * 根据用户手机号查询用户是否存在数据库中
     * @param phoneNumber   手机号，调用前需保证不为空串
     * @return [Boolean]    用户是否存在，true为存在
     */
    fun isUserExists(db: SQLiteDatabase, phoneNumber: String): Boolean {
        val cursor =
            db.rawQuery("select count(*) from User where phoneNumber = '$phoneNumber'", null)
        cursor.moveToLast()
        val count = cursor.getInt(0)
        cursor.close()
        return count == 1
    }

    /**
     * 插入一条User数据
     * @param phoneNumber   手机号，调用前需保证不为空串
     * @param password      密码，调用前需保证不为空串
     * @return [Int]        插入的User.id，插入失败返回-1
     */
    fun insertUser(db: SQLiteDatabase, phoneNumber: String, password: String): Int {
        val values = ContentValues().apply {
            put("name", "undefined")
            put("age", -1)
            put("sex", "undefined")
            put("phoneNumber", phoneNumber)
            put("password", password)
            put("address", "undefined")
            put("createTime", DateTimeUtils.getFormattedDateTime())
        }
        // insert方法会返回新创建行的ID；如果在插入数据时出错，会返回-1
        return db.insert("User", null, values).toInt()
    }

    /**
     * 根据用户手机号返回用户密码
     * @param phoneNumber   手机号，调用前需保证不为空串
     * @return [String]     对应的密码。若找不到用户，返回null
     */
    fun getUserPassword(db: SQLiteDatabase, phoneNumber: String): String? {
        var find = false
        lateinit var password: String
        val cursor =
            db.rawQuery("select password from User where phoneNumber = '$phoneNumber'", null)
        if (cursor.moveToFirst()) {
            find = true
            password = cursor.getString(cursor.getColumnIndex("password")).trim()
        }
        cursor.close()
        return if (find) password else null
    }

    /**
     * 根据手机号和属性名修改一条用户数据一项属性
     * @param phoneNumber   手机号
     * @param attributeName 要修改的属性名
     * @return [Boolean]    是否修改成功，true = 成功
     */
    fun updateUserAttribute(
        db: SQLiteDatabase,
        phoneNumber: String,
        attributeName: String,
        attributeValue: String
    ): Boolean {
        val values = ContentValues()
        values.put(attributeName, attributeValue)
        val updateRowCount = db.update("User", values, "phoneNumber = ?", arrayOf(phoneNumber))
        return updateRowCount == 1
    }

    /**
     * 修改一条用户数据的密码
     * @param phoneNumber   手机号
     * @param password      密码
     * @return [Boolean]    是否修改成功，true = 成功
     */
    fun updateUserPassword(db: SQLiteDatabase, phoneNumber: String, password: String) =
        updateUserAttribute(db, phoneNumber, "password", password)
    // endregion

    // region Message [update 2022-01-01]
    private fun insertMessage(db: SQLiteDatabase) {
        messageList.add(
            Message(
                1,
                context.getString(R.string.msgType_systemNotification),
                context.getString(R.string.msgTitle_welcome),
                context.getString(R.string.msgContent_welcome),
                context.getString(R.string.msgState_unread),
                1,
                2,
                ImageUtils.getImgByte(context, R.drawable.bg_eyehelp_logo),
                context.getString(R.string.msgSendTime_welcome)
            )
        )
        messageList.add(
            Message(
                2,
                context.getString(R.string.msgType_systemNotification),
                context.getString(R.string.msgTitle_clockInReminder),
                context.getString(R.string.msgContent_kneadingAndPattingTherapy),
                context.getString(R.string.msgState_unread),
                1,
                2,
                ImageUtils.getImgByte(context, R.drawable.bg_eyehelp_clock_in),
                context.getString(R.string.msgSendTime_kneadingAndPattingTherapy)
            )
        )
        messageList.add(
            Message(
                3,
                context.getString(R.string.msgType_systemNotification),
                context.getString(R.string.msgTitle_clockInReminder),
                context.getString(R.string.msgContent_acupointTherapy),
                context.getString(R.string.msgState_unread),
                1,
                2,
                ImageUtils.getImgByte(context, R.drawable.bg_eyehelp_clock_in),
                context.getString(R.string.msgSendTime_acupointTherapy)
            )
        )
        for (msg in messageList) {
            insertMessage(db, msg)
        }
    }

    /**
     * 插入一条Message数据
     * @param msg       要插入的Message数据，不需要Message.id
     * @return [Int]    插入的Message.id，插入失败返回-1
     */
    fun insertMessage(db: SQLiteDatabase, msg: Message): Int {
        val values = ContentValues().apply {
            put("type", msg.type)
            put("title", msg.title)
            put("content", msg.content)
            put("state", msg.state)
            put("senderId", msg.senderId)
            put("receiverId", msg.receiverId)
            put("image", msg.image)
            put("sendTime", msg.sendTime)
        }
        return db.insert("Message", null, values).toInt()
    }

    /**
     * 返回指定用户id的Message列表
     * @param id            用户id
     * @return [ArrayList]  Message列表，若无Message则返回null
     */
    fun getMessage(db: SQLiteDatabase, id: Int): ArrayList<Message>? {
        val projection = arrayOf(
            "id",
            "type",
            "title",
            "content",
            "state",
            "senderId",
            "receiverId",
            "image",
            "sendTime"
        )
        val selection = "receiverId = ?"
        val selectionArgs = arrayOf("$id")
        val cursor = db.query(
            "Message",
            projection,
            selection, selectionArgs, null, null, null
        )

        val messageList = ArrayList<Message>()
        with(cursor) {
            while (moveToNext()) {
                messageList.add(
                    Message(
                        getInt(getColumnIndex("id")),
                        getString(getColumnIndex("type")).trim(),
                        getString(getColumnIndex("title")).trim(),
                        getString(getColumnIndex("content")).trim(),
                        getString(getColumnIndex("state")).trim(),
                        getInt(getColumnIndex("senderId")),
                        getInt(getColumnIndex("receiverId")),
                        getBlob(getColumnIndex("image")),
                        getString(getColumnIndex("sendTime")).trim()
                    )
                )
            }
        }
        cursor.close()
        return if (messageList.isNotEmpty()) messageList else null
    }

    /**
     * 更新数据库中消息的已读状态
     * @param id         用户id
     * @param isRead     已读状态，true为已读，false为未读
     * @return [Boolean] 更新成功则返回true
     */
    fun updateMessageState(db: SQLiteDatabase, id: Int, isRead: Boolean): Boolean {
        val state =
            if (isRead) context.getString(R.string.msgState_read) else context.getString(R.string.msgState_unread)
        val values = ContentValues().apply {
            put("state", state)
        }
        val selection = "id = ?"
        val selectionArgs = arrayOf("$id")
        val count = db.update(
            "Message",
            values,
            selection,
            selectionArgs
        )
        return (count == 1)
    }
    // endregion

    // region Vision
    /**
     * 获取用户基本视力信息
     * @param userId   用户编号
     * @return Vision  用户视力信息
     */
    fun getVision(db: SQLiteDatabase, userId: Int): Vision {
        lateinit var vision: Vision
        val cursor =
            db.rawQuery("select * from Vision where userId = '$userId'", null)
        if (cursor.moveToFirst()) {
            do {
                // 遍历Cursor对象，取出数据并
                vision = Vision(
                    cursor.getInt(cursor.getColumnIndex("id")),
                    cursor.getInt(cursor.getColumnIndex("userId")),
                    cursor.getFloat(cursor.getColumnIndex("visualAcuityLeft")),
                    cursor.getFloat(cursor.getColumnIndex("visualAcuityRight")),
                    cursor.getFloat(cursor.getColumnIndex("correctedVisionLeft")),
                    cursor.getFloat(cursor.getColumnIndex("correctedVisionRight")),
                    cursor.getFloat(cursor.getColumnIndex("axialLengthLeft")),
                    cursor.getFloat(cursor.getColumnIndex("axialLengthRight")),
                    cursor.getFloat(cursor.getColumnIndex("intraocularPressureLeft")),
                    cursor.getFloat(cursor.getColumnIndex("intraocularPressureRight")),
                    cursor.getString(cursor.getColumnIndex("createTime")).trim()
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return vision
    }

//    /**
//     * 返回表的最大id值
//     * @return id
//     */
//    fun getVisionMaxId(db: SQLiteDatabase, tableName: String): Int {
//        val cursor =
//            db.rawQuery("select max(id) from $tableName", null)
//        cursor.moveToLast()
//        val id = cursor.getInt(0)
//        cursor.close()
//        return id
//    }

    /**
     * 更新Vision数据
     * @param vision    vision数据
     * @return Boolean  true：插入成功
     */
    fun updateVision(db: SQLiteDatabase, vision: Vision): Boolean {
        val values = ContentValues().apply {
            put("axialLengthLeft", vision.axialLengthLeft)
            put("visualAcuityRight", vision.visualAcuityRight)
            put("correctedVisionLeft", vision.correctedVisionLeft)
            put("correctedVisionRight", vision.correctedVisionRight)
            put("axialLengthLeft", vision.axialLengthLeft)
            put("axialLengthRight", vision.axialLengthRight)
            put("intraocularPressureLeft", vision.intraocularPressureLeft)
            put("intraocularPressureRight", vision.intraocularPressureRight)
            put("createTime", vision.createTime)
        }

        val selection = "userId = ?"
        val selectionArgs = arrayOf("${vision.userId}")
        val count = db.update(
            "Vision",
            values,
            selection,
            selectionArgs
        )
        return (count == 1)
    }
    // endregion

    // region HistoricalVision
    /**
     * 获取用户历史一年内视力信息
     * @param userId   用户编号
     * @return HistoricalVisionList  史一年内视力信息
     */
    fun getHistoricalVisionList(db: SQLiteDatabase, userId: Int): ArrayList<HistoricalVision> {
        val historicalVisionList = ArrayList<HistoricalVision>()
        lateinit var historicalVision: HistoricalVision
        val cursor =
            db.rawQuery("select * from HistoricalVision where userId = '$userId'", null)
        if (cursor.moveToFirst()) {
            do {
                // 遍历Cursor对象，取出数据并
                historicalVision = HistoricalVision(
                    cursor.getInt(cursor.getColumnIndex("id")),
                    cursor.getInt(cursor.getColumnIndex("userId")),
                    cursor.getString(cursor.getColumnIndex("type")).trim(),
                    cursor.getString(cursor.getColumnIndex("position")).trim(),
                    cursor.getFloat(cursor.getColumnIndex("jan")),
                    cursor.getFloat(cursor.getColumnIndex("feb")),
                    cursor.getFloat(cursor.getColumnIndex("mar")),
                    cursor.getFloat(cursor.getColumnIndex("apr")),
                    cursor.getFloat(cursor.getColumnIndex("may")),
                    cursor.getFloat(cursor.getColumnIndex("jun")),
                    cursor.getFloat(cursor.getColumnIndex("jul")),
                    cursor.getFloat(cursor.getColumnIndex("aug")),
                    cursor.getFloat(cursor.getColumnIndex("sep")),
                    cursor.getFloat(cursor.getColumnIndex("oct")),
                    cursor.getFloat(cursor.getColumnIndex("nov")),
                    cursor.getFloat(cursor.getColumnIndex("dec")),
                    cursor.getString(cursor.getColumnIndex("createTime")).trim()
                )
                historicalVisionList.add((historicalVision))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return historicalVisionList
    }
    // endregion

    // region
    /**
     * 返回所有Prescription
     * @return Prescription列表
     */
    fun getAllPrescription(db: SQLiteDatabase): ArrayList<Prescription> {
        val prescriptionList = ArrayList<Prescription>()
        val cursor = db.rawQuery("select * from Prescription", null)
        if (cursor.moveToFirst()) {
            do {
                // 遍历Cursor对象，取出数据并
                val prescription = Prescription(
                    cursor.getInt(cursor.getColumnIndex("id")),
                    cursor.getString(cursor.getColumnIndex("name")).trim(),
                    cursor.getString(cursor.getColumnIndex("function")).trim(),
                    cursor.getString(cursor.getColumnIndex("component")).trim(),
                    cursor.getString(cursor.getColumnIndex("usage")).trim(),
                    "",
                    "",
                    "",
                    cursor.getString(cursor.getColumnIndex("createTime")).trim()
                )
                prescriptionList.add(prescription)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return prescriptionList
    }
    // endregion

    // region Appointment [update 2022-01-01]
    /**
     * 插入一条Appointment数据
     * @param appointment   要插入的Appointment数据，不需要Message.id
     * @return [Boolean]    插入成功=true
     */
    fun insertAppointment(db: SQLiteDatabase, appointment: Appointment): Boolean {
        val values = ContentValues().apply {
            put("location", appointment.location)
            put("hospital", appointment.hospital)
            put("physician", appointment.physician)
            put("type", appointment.type)
            put("contactNumber", appointment.contactNumber)
            put("familyMember", appointment.familyMember)
            put("note", appointment.note)
            put("time", appointment.time)
            put("state", appointment.state)
            put("submitTime", appointment.submitTime)
        }
        val insertRowCount = db.insert("Appointment", null, values)
        return (insertRowCount != -1L)
    }


    /**
     * 返回指定用户phoneNumber的Appointment列表
     * @param phoneNumber   用户手机号码
     * @return [ArrayList]  Appointment列表，若无Appointment则返回null
     */
    fun getAppointment(db: SQLiteDatabase, phoneNumber: String): ArrayList<Appointment>? {
        val projection = arrayOf(
            "location",
            "hospital",
            "physician",
            "type",
            "contactNumber",
            "familyMember",
            "note",
            "time",
            "state",
            "submitTime"
        )
        val selection = "contactNumber = ?"
        val selectionArgs = arrayOf(phoneNumber)
        val cursor = db.query(
            "Appointment",
            projection,
            selection, selectionArgs, null, null, null
        )

        val appointments = ArrayList<Appointment>()
        with(cursor) {
            while (moveToNext()) {
                appointments.add(
                    Appointment(
                        getString(getColumnIndex("location")).trim(),
                        getString(getColumnIndex("hospital")).trim(),
                        getString(getColumnIndex("physician")).trim(),
                        getString(getColumnIndex("type")).trim(),
                        getString(getColumnIndex("contactNumber")).trim(),
                        getString(getColumnIndex("familyMember")).trim(),
                        getString(getColumnIndex("note")).trim(),
                        getString(getColumnIndex("time")).trim(),
                        getString(getColumnIndex("state")).trim(),
                        getString(getColumnIndex("submitTime")).trim()
                    )
                )
            }
        }
        cursor.close()
        return if (appointments.isNotEmpty()) appointments else null
    }
    // endregion

    // region Feedback [update 2022-01-01]
    /**
     * 插入一条Feedback数据
     * @param feedback      要插入的Feedback数据
     * @return [Boolean]    true = 插入成功
     */
    fun insertFeedback(db: SQLiteDatabase, feedback: Feedback): Boolean {
        val c = db.rawQuery("select * from Feedback", null)
        val rowsCount = c.count
        c.close()

        val values = ContentValues().apply {
            if (rowsCount == 0) {
                // 表中无数据，要使id自增，需先添加一个基础id=1
                put("id", 1)
            }
            put("userId", feedback.userId)
            put("type", feedback.type)
            put("content", feedback.content)
            put("submitTime", feedback.submitTime)
        }
        val insertRowCount = db.insert("Feedback", null, values)
        return (insertRowCount != -1L)
    }
    // endregion
}