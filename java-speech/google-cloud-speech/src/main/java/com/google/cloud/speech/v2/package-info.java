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
 * A client to Cloud Speech-to-Text API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= SpeechClient =======================
 *
 * <p>Service Description: Enables speech transcription and resource management.
 *
 * <p>Sample for SpeechClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (SpeechClient speechClient = SpeechClient.create()) {
 *   RecognizerName name = RecognizerName.of("[PROJECT]", "[LOCATION]", "[RECOGNIZER]");
 *   Recognizer response = speechClient.getRecognizer(name);
 * }
 * }</pre>
 *
 * <h2>Long-running operation resumption and cancellation</h2>
 *
 * <pre>
 * Long-running operations return an operation resource name immediately from the initial RPC while work continues asynchronously on Google Cloud. A worker can persist that operation name and resume progress polling in a new process or client instance without starting a duplicate operation.
 *
 * Client-side wait timeouts and local future or context cancellations stop local waiting or polling only; the remote operation continues executing and billing on Google Cloud. Stopping remote work requires an explicit CancelOperation RPC, and FAILED_PRECONDITION (already completed) or UNIMPLEMENTED (cancellation unsupported) responses are terminal errors that must not be retried.
 *
 * - `OperationFuture.cancel(boolean)` and `OperationFuture.get(timeout, unit)` stop local tracking or waiting only and never cancel server-side execution; polling expiration throws `CancellationException` while the remote operation keeps running.
 * - Resume a persisted operation across restarts with `batchRecognizeOperationCallable().resumeFutureCall(name)` without starting a new job, and request server cancellation via `getOperationsClient().cancelOperation(name)` or `batchRecognizeOperationCallable().cancel(name)`, treating `FailedPreconditionException` and `UnimplementedException` as terminal non-retryable responses.
 * </pre>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.speech.v2;

import javax.annotation.Generated;
