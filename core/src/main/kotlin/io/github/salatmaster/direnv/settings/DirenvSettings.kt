package io.github.salatmaster.direnv.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.util.xmlb.XmlSerializerUtil
import kotlin.time.Duration.Companion.seconds

/**
 * Per-project plugin settings.
 *
 * Deliberately holds no loaded environment. direnv output frequently contains secrets and must
 * never reach disk, so the environment cache lives in memory in DirenvService instead.
 */
@Service(Service.Level.PROJECT)
@State(name = "DirenvSettings", storages = [Storage("direnv.xml")])
class DirenvSettings : PersistentStateComponent<DirenvSettings.State> {

    class State {
        @JvmField
        var enabled: Boolean = true

        @JvmField
        var executablePath: String = "direnv"

        @JvmField
        var autoLoad: Boolean = true

        @JvmField
        var watchFiles: Boolean = true

        /**
         * Whether to inject the direnv environment into the IDE's built-in terminal.
         *
         * Enabled by default so terminals work without installing direnv's shell hook. Turning it
         * off lets shells with the hook load .envrc themselves and avoids IntelliJ's
         * LocalTerminalDirectRunner logging terminal environment diffs (including values) to
         * idea.log at INFO level (#42).
         */
        @JvmField
        var injectTerminal: Boolean = true

        /** Generous by default: a first nix or devbox build routinely takes minutes. */
        @JvmField
        var timeoutSeconds: Int = 120

        /**
         * Extra variables passed to direnv itself, e.g. NIX_PATH.
         * User-authored configuration, not direnv output, so persisting it is safe.
         */
        // XmlSerializer fills the map in place, copyBean replaces it.
        @Suppress("DoubleMutabilityForCollection")
        @JvmField
        var extraEnv: MutableMap<String, String> = linkedMapOf()
    }

    private val internalState = State()

    override fun getState(): State = internalState

    override fun loadState(state: State) {
        XmlSerializerUtil.copyBean(state, internalState)
    }

    fun timeoutMs(): Int = internalState.timeoutSeconds.seconds.inWholeMilliseconds.toInt()

    companion object {
        fun getInstance(project: Project): DirenvSettings = project.service()
    }
}
