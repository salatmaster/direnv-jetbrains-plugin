package io.github.salatmaster.direnv.rust

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.github.salatmaster.direnv.toolchain.ToolchainMachine
import org.rust.cargo.project.workspace.StandardLibrary
import org.rust.cargo.toolchain.RsToolchainProvider
import org.rust.cargo.toolchain.tools.rustup
import java.nio.file.Files
import java.nio.file.Path

/**
 * Holds the Rust plugin to what the suggestions rely on: that a directory of links to cargo and
 * rustc is a toolchain to it, and that it reads standard library sources in the shapes offered. If
 * a release of the plugin changes either, this is where it shows.
 */
class DirenvRustToolchainAcceptanceTest : BasePlatformTestCase() {

    @IgnorableReturnValue
    private fun tool(dir: Path, name: String): Path {
        val file = Files.createDirectories(dir).resolve(ToolchainMachine.Local.executable(name))
        Files.createFile(file).toFile().setExecutable(true)
        return file
    }

    fun `test linked tools make a toolchain the Rust plugin accepts`() {
        val temp = Files.createTempDirectory("rust-toolchain")
        val tools = listOf(tool(temp.resolve("cargo/bin"), "cargo"), tool(temp.resolve("rustc/bin"), "rustc"))
        val directory = DirenvRustToolchains.linkedDirectory(temp.resolve("links"), tools)

        DirenvRustToolchains.link(directory, tools)

        val toolchain = RsToolchainProvider.getToolchain(directory)
        assertNotNull(toolchain)
        assertTrue(toolchain!!.looksLikeValidToolchain())
    }

    fun `test the tools apart are not a toolchain to it`() {
        // The reason linking exists at all: neither directory direnv names would be accepted.
        val temp = Files.createTempDirectory("rust-toolchain")
        val cargo = tool(temp.resolve("cargo/bin"), "cargo")
        tool(temp.resolve("rustc/bin"), "rustc")

        assertFalse(RsToolchainProvider.getToolchain(cargo.parent)!!.looksLikeValidToolchain())
    }

    fun `test rustup in the toolchain directory is what makes the plugin fetch sources itself`() {
        // Sources are not offered then, because the plugin would never read them.
        val bin = Files.createTempDirectory("rust-toolchain").resolve("bin")
        tool(bin, "cargo")
        tool(bin, "rustc")
        assertNull(RsToolchainProvider.getToolchain(bin)!!.rustup(bin))

        tool(bin, "rustup")
        assertNotNull(RsToolchainProvider.getToolchain(bin)!!.rustup(bin))
    }

    fun `test the standard library sources offered are ones the Rust plugin accepts`() {
        val temp = Files.createTempDirectory("rust-sources").toRealPath()
        val library = temp.resolve("rust-lib-src")
        val checkout = temp.resolve("rust")
        for (dir in listOf(library, checkout.resolve("library"))) {
            for (crate in listOf("core", "alloc", "std")) {
                Files.createFile(Files.createDirectories(dir.resolve(crate).resolve("src")).resolve("lib.rs"))
            }
            Files.createFile(dir.resolve("Cargo.toml"))
        }

        for ((sources, expectedSrcDir) in listOf(library to library, checkout to checkout.resolve("library"))) {
            assertTrue(DirenvRustToolchains.isStandardLibrary(sources))
            assertEquals(expectedSrcDir, StandardLibrary.findSrcDir(sources))
            assertTrue(StandardLibrary.looksLikeValidStdlibDir(sources))
        }
    }
}
