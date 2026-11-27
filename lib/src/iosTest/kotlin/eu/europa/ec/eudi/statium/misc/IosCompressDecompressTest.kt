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

import eu.europa.ec.eudi.statium.DEFAULT_MAXIMUM_DECOMPRESSED_SIZE
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class IosCompressDecompressTest {

    private val originalData = "Hello, this is a test of ZLIB compression and decompression!".encodeToByteArray()

    @Test
    fun compressProducesZlibFormat() = runTest {
        val compressed = IosCompress(coroutineContext)(originalData)

        // ZLIB header (RFC1950): CM = 8 (deflate), CINFO = 7 (32K window), FLEVEL = 3 (best compression)
        assertEquals(0x78, compressed[0].toInt() and 0xFF)
        assertEquals(0xDA, compressed[1].toInt() and 0xFF)
        assertTrue(compressed.size < originalData.size + 10)
    }

    @Test
    fun decompressReadsZlibProducedElsewhere() = runTest {
        // ZLIB stream of originalData, produced by a reference zlib implementation (default level)
        val compressed = Base64.decode("eJzzSM3JyddRKMnILFbILFZIVChJLS5RyE9TiPLxdFJIzs8tKEotLs7Mz1NIzEtRSElFElEEAHuWFX0=")
        val decompressed = IosDecompress(coroutineContext, DEFAULT_MAXIMUM_DECOMPRESSED_SIZE)(compressed)
        assertContentEquals(originalData, decompressed)
    }

    @Test
    fun roundTrip() = runTest {
        val largeData = ByteArray(100_000) { (it % 7).toByte() }
        val compressed = IosCompress(coroutineContext)(largeData)
        val decompressed = IosDecompress(coroutineContext, DEFAULT_MAXIMUM_DECOMPRESSED_SIZE)(compressed)
        assertContentEquals(largeData, decompressed)
    }

    @Test
    fun decompressFailsWhenDecompressedArrayExceedsMaximumAllowedSize() = runTest {
        val compressed = IosCompress(coroutineContext)(originalData)
        val exception = assertFailsWith<IllegalStateException> { IosDecompress(coroutineContext, 16)(compressed) }
        assertEquals("Decompressed ByteArray exceeds maximum allowed size", exception.message)
    }
}
