package com.atrium

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class AtriumApplication

fun main(args: Array<String>) {
	runApplication<AtriumApplication>(*args)
}
