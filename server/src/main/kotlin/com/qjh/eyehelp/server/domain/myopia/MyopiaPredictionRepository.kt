package com.qjh.eyehelp.server.domain.myopia

import org.springframework.data.jpa.repository.JpaRepository

interface MyopiaPredictionRepository : JpaRepository<MyopiaPrediction, Long> {
    fun findFirstByUserIdOrderByCreatedAtDesc(userId: Long): MyopiaPrediction?
}
