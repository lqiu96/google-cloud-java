/*
 * Copyright 2021 Google LLC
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

package com.google.cloud.pubsub.v1;

/**
 * Server acknowledgment status returned by the {@link com.google.api.core.ApiFuture} from {@link
 * AckReplyConsumerWithResponse#ack()} and {@link AckReplyConsumerWithResponse#nack()}.
 *
 * <p>On subscriptions with exactly-once delivery enabled, the future completes normally with one of
 * these values rather than throwing an exception for server-rejected acknowledgments. Only {@link
 * #SUCCESSFUL} confirms message settlement; permanent failures ({@link #INVALID}, {@link
 * #PERMISSION_DENIED}, {@link #FAILED_PRECONDITION}) fail immediately without retrying.
 */
public enum AckResponse {
  /**
   * The caller lacks permission to acknowledge or modify the ack deadline on the subscription. This
   * is a permanent failure and is not retried.
   */
  PERMISSION_DENIED,
  /**
   * The subscription is in a state that prevents the operation (for example, a failed precondition
   * such as CMEK unavailability or subscription state error). This is a permanent failure and is
   * not retried.
   */
  FAILED_PRECONDITION,
  /**
   * The operation succeeded. On exactly-once delivery subscriptions, this confirms the message is
   * settled and will not be redelivered.
   */
  SUCCESSFUL,
  /**
   * The ack ID is invalid or the message lease expired before acknowledgment completed ({@code
   * PERMANENT_FAILURE_INVALID_ACK_ID}). This is a permanent failure and is not retried; the message
   * is not settled and may be redelivered.
   */
  INVALID,
  /**
   * The operation failed due to another non-retryable error, client shutdown, or handler exception.
   * The message is not settled and may be redelivered.
   */
  OTHER
}
