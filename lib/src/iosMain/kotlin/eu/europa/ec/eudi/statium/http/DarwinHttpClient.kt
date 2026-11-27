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
package eu.europa.ec.eudi.statium.http

import io.ktor.client.*
import io.ktor.client.engine.darwin.*

/**
 * Creates Ktor [HttpClient] instances backed by the Darwin (NSURLSession) engine.
 *
 * Intended for Swift consumers of the Statium XCFramework, that cannot create a Ktor [HttpClient] on their own,
 * e.g. to pass it to [eu.europa.ec.eudi.statium.GetStatusListToken.usingJwt]
 * or [eu.europa.ec.eudi.statium.GetStatusListToken.usingCwt].
 *
 * From Swift:
 * ```swift
 * let httpClient = DarwinHttpClient.shared.create()
 * // ...
 * httpClient.close()
 * ```
 *
 * Callers own the returned client and should [close][HttpClient.close] it when no longer needed.
 */
public object DarwinHttpClient {

    /**
     * Creates a new [HttpClient] using the Darwin engine with its default configuration.
     */
    public fun create(): HttpClient = HttpClient(Darwin)
}
