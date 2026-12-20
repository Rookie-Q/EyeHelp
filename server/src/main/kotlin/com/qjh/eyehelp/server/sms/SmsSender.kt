package com.qjh.eyehelp.server.sms

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

/**
 * 短信发送抽象。阶段 2 接入真实短信服务商时新增实现替换控制台实现。
 */
interface SmsSender {
    fun send(phone: String, code: String, purpose: String)
}

@Component
class ConsoleSmsSender : SmsSender {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(phone: String, code: String, purpose: String) {
        log.warn("开发模式短信：phone={}, purpose={}, code={}", phone, purpose, code)
    }
}
