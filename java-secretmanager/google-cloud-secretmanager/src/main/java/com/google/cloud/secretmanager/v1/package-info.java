/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * A client to Secret Manager API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= SecretManagerServiceClient =======================
 *
 * <p>Service Description: Secret Manager Service
 *
 * <p>Manages secrets and operations using those secrets. Implements a REST model with the following
 * objects:
 *
 * <ul>
 *   <li>[Secret][google.cloud.secretmanager.v1.Secret]
 *   <li>[SecretVersion][google.cloud.secretmanager.v1.SecretVersion]
 * </ul>
 *
 * <p>Sample for SecretManagerServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SecretManagerServiceClient secretManagerServiceClient =
 *     SecretManagerServiceClient.create()) {
 *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
 *   String secretId = "secretId945974251";
 *   Secret secret = Secret.newBuilder().build();
 *   Secret response = secretManagerServiceClient.createSecret(parent, secretId, secret);
 * }
 * }</pre>
 *
 * <h2>Per-call headers, timeouts, and call contexts</h2>
 *
 * <pre>
 * Per-request dynamic headers (such as tenant correlation headers and response field masks) and per-request timeouts must be attached on a fresh call context or per-call option for each RPC rather than mutating shared client settings or reusing a parent call context across concurrent calls.
 *
 * Client-level header providers are static or evaluated once during client startup, and mutating or merging headers onto a reused call context causes cross-tenant leakage or duplicate header values across requests and retries. Keep transient errors such as UNAVAILABLE retryable within the call's timeout budget with identical single-value headers while failing fast on permanent NOT_FOUND and PERMISSION_DENIED errors.
 *
 * - `HeaderProvider.getHeaders()` is cached once at client startup (never evaluated per RPC) and generated flattened client methods do not accept `ApiCallContext`; attach per-call overrides via `client.accessSecretVersionCallable().call(request, GrpcCallContext.createDefault().withExtraHeaders(...).withTimeoutDuration(...))`.
 * - `ApiCallContext` is immutable: `withTimeoutDuration` only tightens an existing timeout (clear with `null` first to lengthen) and bypasses `RetrySettings` `totalTimeoutDuration` clamping per attempt, while `merge()` appends `extraHeaders` instead of replacing; keep `StatusCode.Code.UNAVAILABLE` retryable without retrying `NOT_FOUND` or `PERMISSION_DENIED`.
 * </pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.secretmanager.v1;

import javax.annotation.Generated;
