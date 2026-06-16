package com.kstd.lezhin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.runApplication
import org.springframework.data.jpa.repository.config.EnableJpaRepositories

@SpringBootApplication(scanBasePackages = ["com.kstd.lezhin"])
@EntityScan("com.kstd.lezhin")
@EnableJpaRepositories("com.kstd.lezhin")
class LezhinApplication

fun main(args: Array<String>) {
    runApplication<LezhinApplication>(*args)
}
