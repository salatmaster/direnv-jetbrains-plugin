package io.github.salatmaster.direnv.direnv

import kotlinx.serialization.json.JsonPrimitive
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.DeflaterOutputStream

/** Writes the gzenv format [DirenvWatchesCodec] reads, the way direnv does, to build fixtures. */
object DirenvWatchesEncoder {

    fun encode(watches: List<DirenvWatch>): String {
        val body = watches.joinToString(",") { watch ->
            """{"path":${quote(watch.path.toString())},"modtime":${watch.modtime},"exists":${watch.exists}}"""
        }
        return encodeRawJson("[$body]")
    }

    fun encodeRawJson(rawJson: String): String {
        val buffer = ByteArrayOutputStream()
        DeflaterOutputStream(buffer).use { it.write(rawJson.toByteArray(Charsets.UTF_8)) }
        return Base64.getUrlEncoder().encodeToString(buffer.toByteArray())
    }

    private fun quote(value: String): String = JsonPrimitive(value).toString()
}
