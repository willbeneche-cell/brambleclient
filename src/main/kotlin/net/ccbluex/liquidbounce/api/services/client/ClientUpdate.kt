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
package net.ccbluex.liquidbounce.api.services.client

import com.google.gson.annotations.SerializedName
import com.vdurmont.semver4j.Semver
import kotlinx.coroutines.async
import net.ccbluex.liquidbounce.LiquidBounce
import net.ccbluex.liquidbounce.api.core.HttpClient
import net.ccbluex.liquidbounce.api.core.HttpMethod
import net.ccbluex.liquidbounce.api.core.bodyAsJson
import net.ccbluex.liquidbounce.api.core.ioScope
import net.ccbluex.liquidbounce.utils.client.GitInfo
import net.ccbluex.liquidbounce.utils.client.logger

object ClientUpdate {

    /** A release on GitHub. Its tag is the version, `v0.43.0`. */
    data class Release(
        val id: Int,
        @SerializedName("tag_name") val tag: String,
        val name: String?,
        @SerializedName("published_at") val publishedAt: String,
        @SerializedName("html_url") val url: String,
    ) {
        val version get() = tag.removePrefix("v")
    }

    /**
     * The newest release, when it is newer than this client. None is looked for while `releases_repository` in
     * gradle.properties is empty.
     */
    val update = ioScope.async {
        val repository = GitInfo.get("releases.repository")
        if (repository.isNullOrEmpty()) {
            return@async null
        }

        runCatching {
            HttpClient.request("https://api.github.com/repos/$repository/releases/latest", HttpMethod.GET)
                .bodyAsJson<Release>()
                .takeIf {
                    Semver(it.version, Semver.SemverType.LOOSE)
                        .isGreaterThan(Semver(LiquidBounce.clientVersion, Semver.SemverType.LOOSE))
                }
        }.onFailure { exception ->
            logger.error("Failed to check for update", exception)
        }.getOrNull()
    }

}
