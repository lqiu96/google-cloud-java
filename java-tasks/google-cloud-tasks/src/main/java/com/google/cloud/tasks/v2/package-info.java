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
 * A client to Cloud Tasks API
 *
 * <p>The interfaces provided are listed below, along with usage samples.
 *
 * <p>======================= CloudTasksClient =======================
 *
 * <p>Service Description: Cloud Tasks allows developers to manage the execution of background work
 * in their applications.
 *
 * <p>Sample for CloudTasksClient:
 *
 * <pre>{@code
 * // This snippet has been automatically generated and should be regarded as a code template only.
 * // It will require modifications to work:
 * // - It may require correct/in-range values for request initialization.
 * // - It may require specifying regional endpoints when creating the service client as shown in
 * // https://cloud.google.com/java/docs/setup#configure_endpoints_for_the_client_library
 * try (CloudTasksClient cloudTasksClient = CloudTasksClient.create()) {
 *   QueueName name = QueueName.of("[PROJECT]", "[LOCATION]", "[QUEUE]");
 *   Queue response = cloudTasksClient.getQueue(name);
 * }
 * }</pre>
 *
 * <p>Behavioral notes for {@link CloudTasksClient}:
 *
 * <ul>
 *   <li><strong>Task response views:</strong> {@code getTask} and {@code listTasks} default {@code
 *       responseView} to {@link Task.View#BASIC}, which omits payload bodies for both HTTP targets
 *       ({@link HttpRequest#getBody()}) and App Engine targets ({@link
 *       AppEngineHttpRequest#getBody()}). Convenience overloads {@code getTask(TaskName/String)}
 *       and {@code listTasks(QueueName/String)} always use {@code BASIC}; pass {@link
 *       GetTaskRequest} or {@link ListTasksRequest} with {@code setResponseView(Task.View.FULL)}
 *       (requiring {@code cloudtasks.tasks.fullView} IAM permission) to retrieve payload bodies.
 *   <li><strong>Task deduplication and tombstones:</strong> Caller-assigned task names deduplicate
 *       enqueues by returning {@code ALREADY_EXISTS}. Deleted or completed task names remain
 *       tombstoned (typically 1 hour and up to 24 hours, or up to 9 days on legacy {@code
 *       queue.yaml}/{@code queue.xml} queues), so rescheduling requires a new or server-generated
 *       task name.
 *   <li><strong>Retries and permanent errors:</strong> {@code createTask} has no default retry
 *       policy in generated clients (configure via {@link
 *       CloudTasksSettings.Builder#createTaskSettings()}). Retrying {@code UNAVAILABLE} on a named
 *       task may observe {@code ALREADY_EXISTS} if the first attempt succeeded before
 *       disconnecting. {@code NOT_FOUND} and {@code PERMISSION_DENIED} are permanent errors.
 * </ul>
 */
@Generated("by gapic-generator-java")
package com.google.cloud.tasks.v2;

import javax.annotation.Generated;
