/*
 * Copyright 2016 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

/**
 * A client for Cloud Logging - Real-time log management and analysis.
 *
 * <p>Here's a simple usage example for using google-cloud from Compute Engine/App Engine Flexible.
 * This example shows how to write and list log entries. For the complete source code see <a
 * href="https://github.com/googleapis/google-cloud-java/tree/master/google-cloud-examples/src/main/java/com/google/cloud/examples/logging/snippets/WriteAndListLogEntries.java">
 * WriteAndListLogEntries.java</a>.
 *
 * <pre>{@code
 * LoggingOptions options = LoggingOptions.getDefaultInstance();
 * try(Logging logging = options.getService()) {
 *
 *   LogEntry firstEntry = LogEntry.newBuilder(StringPayload.of("message"))
 *       .setLogName("test-log")
 *       .setResource(MonitoredResource.builder("global")
 *           .addLabel("project_id", options.getProjectId())
 *           .build())
 *       .build();
 *   logging.write(Collections.singleton(firstEntry));
 *
 *   Page<LogEntry> entries = logging.listLogEntries(
 *   EntryListOption.filter("logName=projects/" + options.getProjectId() + "/logs/test-log"));
 *   Iterator<LogEntry> entryIterator = entries.iterateAll();
 *   while (entryIterator.hasNext()) {
 *     System.out.println(entryIterator.next());
 *   }
 * }
 * }</pre>
 *
 * <p>This second example shows how to use a {@link java.util.logging.Logger} to write log entries
 * to Cloud Logging. The snippet installs a Cloud Logging handler using {@code
 * LoggingHandler.addHandler(Logger, LoggingHandler)}. Notice that this could also be done through
 * the {@code logging.properties} file, adding the following line:
 *
 * <pre>
 * {@code com.google.cloud.examples.logging.snippets.AddLoggingHandler.handlers=com.google.cloud.logging.LoggingHandler}
 * </pre>
 *
 * For the complete source code see <a
 * href="https://github.com/googleapis/google-cloud-java/tree/master/google-cloud-examples/src/main/java/com/google/cloud/examples/logging/snippets/AddLoggingHandler.java">
 * AddLoggingHandler.java</a>.
 *
 * <pre>{@code
 * Logger logger = Logger.getLogger(AddLoggingHandler.class.getName());
 * LoggingHandler.addHandler(logger, new LoggingHandler());
 * logger.warning("test warning");
 * }</pre>
 *
 * @see <a href="https://cloud.google.com/logging/">Cloud Logging</a>
 *
 * <h2>Asynchronous buffering, flushing on exit, and synchronous writes</h2>
 *
 * <pre>
 * Cloud Logging client libraries buffer asynchronous log writes in memory and dispatch them
 * in background batches. Unflushed entries are lost when a short-lived process exits unless
 * the logger, handler, or client is flushed or closed before shutdown.
 *
 * Asynchronous writes return before the `WriteLogEntries` RPC completes and report delivery
 * failures asynchronously rather than returning them to the caller. Use the synchronous write
 * path for entries that must reach the backend before the call returns and must surface
 * non-retryable RPC errors such as `PERMISSION_DENIED` immediately without retry.
 *
 * - In `com.google.cloud.logging.Logging`, `write` defaults to `Synchronicity.ASYNC` with
 *   background GAX batching, printing failures to `System.err` and dropping buffered entries
 *   on JVM exit unless `flush()` or `close()` completes before shutdown.
 * - Switching to `setWriteSynchronicity(Synchronicity.SYNC)` makes `write` wait until the
 *   `WriteLogEntries` RPC completes and throw `LoggingException` immediately on non-retryable
 *   failures such as `PERMISSION_DENIED` (note that GAX batching still applies unless
 *   disabled in `LoggingOptions.Builder.setBatchingSettings`).
 * </pre>
 */
package com.google.cloud.logging;
