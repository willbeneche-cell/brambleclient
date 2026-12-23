/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidBounce is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * LiquidBounce is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with LiquidBounce. If not, see <https://www.gnu.org/licenses/>.
 */
package net.ccbluex.liquidbounce.utils.client.error

import kotlinx.coroutines.future.future
import net.ccbluex.liquidbounce.LiquidBounce
import net.ccbluex.liquidbounce.api.core.ioScope
import net.ccbluex.liquidbounce.api.thirdparty.LogsApi
import net.ccbluex.liquidbounce.utils.client.logger
import net.minecraft.ReportedException
import net.minecraft.SharedConstants
import java.util.concurrent.CompletableFuture

/**
 * What helps to find the cause of a fatal error: the error, the environment and the uploaded log.
 */
internal class ErrorReport(error: Throwable) {

    // Minecraft reports what a screen or a tick throws wrapped in a crash report
    private val cause = (error as? ReportedException)?.cause ?: error

    val summary = cause.javaClass.simpleName.let { name -> cause.message?.let { "$it ($name)" } ?: name }

    val environment = listOf(
        "${LiquidBounce.DISPLAY_NAME} ${LiquidBounce.clientVersion} (${LiquidBounce.clientCommit})",
        "Minecraft ${SharedConstants.getCurrentVersion().name()}",
        "Java ${System.getProperty("java.version")}",
        "${System.getProperty("os.name")} ${System.getProperty("os.arch")}",
    ).joinToString(" · ")

    /** The upload of `latest.log`, once started. */
    var log: CompletableFuture<String>? = null
        private set

    /**
     * Uploads the log unless it is uploaded or on the way.
     */
    fun uploadLog(): CompletableFuture<String> {
        log?.takeUnless { it.isCompletedExceptionally }?.let { return it }

        return ioScope.future {
            LogsApi.upload(checkNotNull(LogsApi.readLatestLog()) { "There is no log" })
        }.whenComplete { _, error ->
            error?.let { logger.error("Failed to upload the log", it) }
        }.also { log = it }
    }

}
