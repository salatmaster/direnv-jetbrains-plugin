package io.github.salatmaster.direnv.gradle

import com.intellij.openapi.progress.ProcessCanceledException
import org.assertj.core.api.Assertions.assertThatCode
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.jetbrains.plugins.gradle.service.execution.GradleExecutionContext
import org.jetbrains.plugins.gradle.settings.GradleExecutionSettings
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy

class DirenvGradleExecutionHelperExtensionTest {

    private val extension = DirenvGradleExecutionHelperExtension()

    /** A context whose first use fails with [failure], standing in for whatever fails further in. */
    private fun contextFailingWith(failure: RuntimeException): GradleExecutionContext {
        val type = GradleExecutionContext::class.java
        return type.cast(Proxy.newProxyInstance(type.classLoader, arrayOf(type)) { _, _, _ -> throw failure })
    }

    @Test
    fun `cancelling the sync is not swallowed`() {
        val context = contextFailingWith(ProcessCanceledException())

        assertThatThrownBy { extension.configureSettings(GradleExecutionSettings(), context) }
            .isInstanceOf(ProcessCanceledException::class.java)
    }

    @Test
    fun `any other failure leaves the Gradle execution alone`() {
        val context = contextFailingWith(IllegalStateException("boom"))

        assertThatCode { extension.configureSettings(GradleExecutionSettings(), context) }.doesNotThrowAnyException()
    }
}
