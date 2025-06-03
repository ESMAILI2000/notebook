package com.medatisco.atisel.ui

import android.annotation.SuppressLint
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.subjects.BehaviorSubject
import java.io.File
import android_serialport_api.SerialPort
import java.io.InputStream

import kotlin.experimental.and
import kotlin.experimental.xor

// ارتباط سریال

private val sentAcknowledges = mutableMapOf<Byte, Boolean>()

private fun generateAcknowledgeByte(register: Byte, value: Byte) = (register xor value) and 0x7f

val port = SerialPort(File("/dev/ttyS4"), 9600, 0,0,0,0,0)
val outputStream = port.outputStream

fun send(register: Byte, value: Byte) {
    val request =
        byteArrayOf(0xff.toByte(), register, value, generateAcknowledgeByte(register, value))
    sentAcknowledges[request[3]] = false

    outputStream.write(request)

//    port.close()
}