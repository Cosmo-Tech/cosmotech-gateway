// Copyright (c) Cosmo Tech.
// Licensed under the MIT license.
package com.cosmotech.gateway.controllers

import java.util.*
import org.junit.jupiter.api.Test
import org.springframework.boot.info.GitProperties
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.test.web.reactive.server.WebTestClient

class GatewayControllerTests {

  @Test
  fun `about returns version information from git properties`() {
    val gitProperties =
        Properties().apply {
          setProperty("build.version", "5.4.0")
          setProperty("commit.id.abbrev", "17527dcd")
        }
    val client =
        WebTestClient.bindToController(GatewayController(GitProperties(gitProperties))).build()

    client
        .get()
        .uri("/about")
        .exchange()
        .expectStatus()
        .isOk
        .expectHeader()
        .contentType(APPLICATION_JSON)
        .expectBody()
        .json(
            """
            {
              "version": {
                "full": "5.4.0-17527dcd",
                "release": "5.4.0",
                "major": 5,
                "minor": 4,
                "patch": 0,
                "label": "",
                "build": "17527dcd"
              }
            }
            """
                .trimIndent(),
        )
  }
}
