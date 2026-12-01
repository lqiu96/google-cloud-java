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
 * A client to Cloud Translation API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= TranslationServiceClient =======================
 *
 * <p>Service Description: Provides natural language translation operations.
 *
 * <p>Sample for TranslationServiceClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (TranslationServiceClient translationServiceClient = TranslationServiceClient.create()) {
 *   LocationName parent = LocationName.of("[PROJECT]", "[LOCATION]");
 *   String targetLanguageCode = "targetLanguageCode-106414698";
 *   List<String> contents = new ArrayList<>();
 *   TranslateTextResponse response =
 *       translationServiceClient.translateText(parent, targetLanguageCode, contents);
 * }
 * }</pre>
 *
 * <p>Behavioral notes for {@link TranslationServiceClient#translateText(TranslateTextRequest)}:
 *
 * <ul>
 *   <li>When {@code mimeType} is omitted or blank, input text is treated as {@code "text/html"},
 *       which escapes characters such as {@code '}, {@code "}, {@code <}, and {@code &} as HTML
 *       entities in responses. Set {@code mimeType} to {@code "text/plain"} for plain text.
 *   <li>Requests using {@code glossaryConfig} require a regional {@code parent} matching the
 *       glossary's location ({@code projects/{project}/locations/{location}}, not {@code global}),
 *       and return glossary-applied results in {@link
 *       TranslateTextResponse#getGlossaryTranslationsList()} rather than {@link
 *       TranslateTextResponse#getTranslationsList()}.
 *   <li>{@code translateText} has no default retry policy in generated clients. Retrying transient
 *       {@code UNAVAILABLE} errors requires explicit retry settings via {@link
 *       TranslationServiceSettings.Builder#translateTextSettings()}; {@code INVALID_ARGUMENT} and
 *       {@code PERMISSION_DENIED} are permanent errors.
 * </ul>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.translate.v3;

import javax.annotation.Generated;
