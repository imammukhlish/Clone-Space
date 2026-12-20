package com.clonespace.virtualization

import java.io.File

/**
 * Stable boundary between CloneSpace product code and a concrete virtualization runtime.
 * A real implementation must provide package/process/service virtualization; storing APK
 * files or creating separate folders alone does NOT clone an Android application.
 */
interface VirtualEngine {
    val engineName: String
    suspend fun initialize(): EngineStatus
    suspend fun installApk(apk: File): InstallResult
    suspend fun launch(packageName: String, instanceId: String): LaunchResult
    suspend fun remove(packageName: String, instanceId: String): Boolean
}

sealed interface EngineStatus {
    data object Ready : EngineStatus
    data class Unavailable(val reason: String) : EngineStatus
}

data class InstallResult(val success: Boolean, val message: String)
data class LaunchResult(val success: Boolean, val message: String)
