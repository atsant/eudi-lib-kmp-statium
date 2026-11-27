/*
 * Copyright (c) 2025-2026 European Commission
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.europa.ec.eudi.statium.misc

import eu.europa.ec.eudi.statium.CompressedByteArray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import okio.Buffer
import okio.Deflater
import okio.IOException
import okio.deflate
import okio.use
import kotlin.coroutines.CoroutineContext

/**
 * Compresses a [ByteArray] using ZLIB/DEFLATE on iOS, backed by Okio and the platform's zlib.
 * Uses the highest available compression level as recommended.
 */
internal class IosCompress(private val context: CoroutineContext = Dispatchers.IO) : Compress {
    override suspend fun invoke(bytes: ByteArray): CompressedByteArray = withContext(context) {
        try {
            val compressed = Buffer()
            // nowrap = false: emit the ZLIB (RFC1950) header and Adler-32 trailer
            compressed.deflate(Deflater(BEST_COMPRESSION, false)).use { deflaterSink ->
                deflaterSink.write(Buffer().write(bytes), bytes.size.toLong())
            }
            compressed.readByteArray()
        } catch (e: Exception) {
            throw IOException("Compression failed", e)
        }
    }

    private companion object {
        /**
         * zlib's Z_BEST_COMPRESSION.
         */
        private const val BEST_COMPRESSION: Int = 9
    }
}
