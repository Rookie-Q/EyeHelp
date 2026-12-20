package com.qjh.eyehelp.activities.main.messageCenter

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.qjh.eyehelp.R
import com.qjh.eyehelp.activities.BaseActivity
import com.qjh.eyehelp.adapter.MessageAdapter
import com.qjh.eyehelp.bean.Message
import com.qjh.eyehelp.data.remote.ApiException
import com.qjh.eyehelp.data.remote.MessageDto
import com.qjh.eyehelp.data.remote.MessageRepository
import com.qjh.eyehelp.utils.ImageUtils
import com.qjh.eyehelp.utils.ToastUtils
import com.qjh.eyehelp.view.TitleBackView
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * 消息中心Activity（对接服务端 /messages 接口）
 * @author  qjh
 * @date    2022-01-01
 * @update  2022-01-01
 */
class MessageCenterActivity : BaseActivity() {

    // region Attributes
    private lateinit var mTitleBackView: TitleBackView
    private lateinit var mRyMessage: RecyclerView
    private lateinit var mTvNoMsg: TextView
    private var messageList: MutableList<Message> = mutableListOf()

    private val messageRepository = MessageRepository()
    private val timeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault())
    // endregion

    // region Functions
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message_center)

        // mTitleBackView
        mTitleBackView = findViewById(R.id.tbv_messageCenter)
        mTitleBackView.setTitle(getString(R.string.title_messageCenter)) // 设置标题为“消息中心”

        // region mRyMessage, mTvNoMsg
        mRyMessage = findViewById(R.id.ry_messageCenter_msg)
        mTvNoMsg = findViewById(R.id.tv_noMessage)
        mRyMessage.addItemDecoration(
            DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
        )
        mRyMessage.layoutManager = LinearLayoutManager(this)
        loadMessages()
        // endregion
    }

    private fun loadMessages() {
        lifecycleScope.launch {
            messageList = try {
                val logo = ImageUtils.getImgByte(this@MessageCenterActivity, R.drawable.bg_eyehelp_logo)
                messageRepository.listAll().mapIndexed { index, dto ->
                    dto.toLocal(index + 1, logo)
                }.toMutableList()
            } catch (e: ApiException) {
                ToastUtils.showShortCenter(
                    this@MessageCenterActivity,
                    e.message ?: getString(R.string.txt_noMessage)
                )
                mutableListOf()
            }
            renderMessages()
        }
    }

    private fun renderMessages() {
        if (messageList.isEmpty()) {
            // 没有消息
            mRyMessage.visibility = View.GONE // 隐藏消息列表
            mTvNoMsg.visibility = View.VISIBLE // 显示“暂无消息”提示
            return
        }
        mTvNoMsg.visibility = View.GONE
        mRyMessage.visibility = View.VISIBLE
        mRyMessage.adapter = MessageAdapter(this, messageList) { message ->
            markMessageRead(message)
        }
    }

    /**
     * 点击消息后同步服务端已读状态，失败不阻塞界面。
     */
    private fun markMessageRead(message: Message) {
        if (message.remoteId <= 0L) {
            return
        }
        lifecycleScope.launch {
            runCatching { messageRepository.markRead(message.remoteId) }
        }
    }

    private fun MessageDto.toLocal(index: Int, logo: ByteArray): Message =
        Message(
            id = index,
            type = type,
            title = title,
            content = content,
            state = getString(if (read) R.string.msgState_read else R.string.msgState_unread),
            senderId = 1,
            receiverId = 0,
            image = logo,
            sendTime = formatTime(createdAt),
            remoteId = id,
        )

    private fun formatTime(raw: String): String =
        runCatching { timeFormatter.format(Instant.parse(raw)) }.getOrDefault(raw)
    // endregion
}
