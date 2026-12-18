package com.vrcn.app.service

import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal actual fun localDateToday(): String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)

internal actual fun localDateYesterday(): String =
    LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
