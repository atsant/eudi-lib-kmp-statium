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
import okio.Inflater
import okio.inflate
import okio.use
import kotlin.coroutines.CoroutineContext

/**
 * Implementation of [Decompress] for iOS, backed by Okio and the platform's zlib.
 */
internal class IosDecompress(
    private val context: CoroutineContext = Dispatchers.IO,
    private val maximumDecompressedSize: Int,
) : Decompress {

    init {
        require(maximumDecompressedSize > 0) {
            "maximumDecompressedSize must be greater than zero"
        }
    }

    /**
     * Decompresses the given byte array using ZLIB/DEFLATE.
     *
     * @param bytes The compressed byte array
     * @return The decompressed byte array
     * @throws Exception if decompression fails
     */
    override suspend fun invoke(
        bytes: CompressedByteArray,
    ): ByteArray = withContext(context) {
        // nowrap = false: expect the ZLIB (RFC1950) header and Adler-32 trailer
        Buffer().write(bytes).inflate(Inflater(false)).use { inflaterSource ->
            val decompressed = Buffer()
            do {
                val read = inflaterSource.read(decompressed, BUFFER_SIZE)
                check(decompressed.size <= maximumDecompressedSize) {
                    "Decompressed ByteArray exceeds maximum allowed size"
                }
            } while (-1L != read)
            decompressed.readByteArray()
        }
    }

    private companion object {
        /**
         * Size used for buffers during decompression i.e., 8KB.
         */
        private const val BUFFER_SIZE: Long = 8192L
    }
}
