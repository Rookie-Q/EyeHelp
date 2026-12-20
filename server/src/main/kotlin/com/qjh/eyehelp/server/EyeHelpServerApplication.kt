package com.qjh.eyehelp.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class EyeHelpServerApplication

fun main(args: Array<String>) {
    runApplication<EyeHelpServerApplication>(*args)
}
