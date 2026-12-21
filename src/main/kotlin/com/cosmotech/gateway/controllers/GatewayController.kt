// Copyright (c) Cosmo Tech.
// Licensed under the MIT license.
package com.cosmotech.gateway.controllers

import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.boot.info.GitProperties
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Mono

@Tag(name = "meta")
@RestController
class GatewayController(private val gitInfoProperties: GitProperties) {

  val version = AboutResponse(versionInfo())

  @GetMapping(value = ["/about"]) fun about(): Mono<AboutResponse> = Mono.just(version)

  private fun versionInfo(): VersionInfo {
    val versionParts = gitInfoProperties.get("build.version")!!.split("-", limit = 2)
    val release = versionParts[0]
    val label = versionParts.getOrElse(1) { "" }
    val (major, minor, patch) = release.split(".").map(String::toInt)
    val build = gitInfoProperties.shortCommitId!!

    return VersionInfo(
        full = listOf(release, label, build).filter(String::isNotEmpty).joinToString("-"),
        release = release,
        major = major,
        minor = minor,
        patch = patch,
        label = label,
        build = build,
    )
  }
}

data class AboutResponse(val version: VersionInfo)

data class VersionInfo(
    val full: String,
    val release: String,
    val major: Int,
    val minor: Int,
    val patch: Int,
    val label: String,
    val build: String,
)
