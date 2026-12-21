// Copyright (c) Cosmo Tech.
// Licensed under the MIT license.
package com.cosmotech.gateway.config

import java.util.Locale
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner
import org.springframework.context.annotation.Configuration
import org.springframework.context.support.ResourceBundleMessageSource
import org.thymeleaf.context.Context
import org.thymeleaf.spring6.SpringTemplateEngine
import org.thymeleaf.spring6.expression.ThymeleafEvaluationContext
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver

class ErrorPageTests {
  @Configuration(proxyBeanMethods = false)
  @EnableConfigurationProperties(CsmGatewayProperties::class)
  class TestConfiguration

  private val runner =
      ReactiveWebApplicationContextRunner()
          .withUserConfiguration(TestConfiguration::class.java)
          .withPropertyValues(
              "csm.platform.gateway.context-path=/tenant",
              "csm.platform.gateway.port=8060",
              "csm.platform.gateway.identity-provider.identity.client-id=gateway-client",
          )

  @Test
  fun `error pages use the default back URL`() {
    assertErrorPages("/")
  }

  @Test
  fun `error pages use the configured back URL`() {
    assertErrorPages("https://example.com/home?from=gateway&lang=fr")
  }

  @Suppress("LongMethod")
  private fun assertErrorPages(backUrl: String) {
    val configuredRunner =
        if (backUrl == "/") {
          runner
        } else {
          runner.withPropertyValues("csm.platform.gateway.error.back-url=$backUrl")
        }

    configuredRunner.run { applicationContext ->
      val resolver =
          ClassLoaderTemplateResolver().apply {
            prefix = "templates/"
            suffix = ".html"
            characterEncoding = "UTF-8"
          }
      val messages =
          ResourceBundleMessageSource().apply {
            setBasename("messages")
            setDefaultEncoding("UTF-8")
          }
      val engine =
          SpringTemplateEngine().apply {
            setTemplateResolver(resolver)
            setTemplateEngineMessageSource(messages)
          }
      val escapedUrl = backUrl.replace("&", "&amp;")
      val headings =
          mapOf(
              Locale.ENGLISH to
                  mapOf(
                      401 to "Unauthorized",
                      403 to "Forbidden",
                      404 to "Page not found",
                      500 to "Internal server error",
                  ),
              Locale.FRENCH to
                  mapOf(
                      401 to "Non authentifié",
                      403 to "Accès interdit",
                      404 to "Page introuvable",
                      500 to "Erreur interne du serveur",
                  ),
          )
      for ((locale, localizedHeadings) in headings) {
        for ((status, heading) in localizedHeadings) {
          val context = Context(locale)
          context.setVariable(
              ThymeleafEvaluationContext.THYMELEAF_EVALUATION_CONTEXT_CONTEXT_VARIABLE_NAME,
              ThymeleafEvaluationContext(applicationContext, null),
          )
          val html = engine.process("error/$status", context)
          assertTrue(
              html.contains("href=\"$escapedUrl\""),
              "Unexpected link in error/$status: $html",
          )
          assertTrue(
              html.contains(">$heading</span>"),
              "Unexpected heading in error/$status: $html",
          )
          assertTrue(html.contains("background-color: #192a30"))
          assertTrue(html.contains("class=\"warning-icon\""))
        }
      }
    }
  }
}
