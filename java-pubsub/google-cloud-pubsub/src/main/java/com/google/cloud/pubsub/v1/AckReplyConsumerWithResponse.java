/*
 * Copyright 2022 Google LLC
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

import com.google.api.core.ApiFuture;
import com.google.api.core.BetaApi;

/**
 * Acknowledging a message in Pub/Sub means that you are done with it, and it will not be delivered
 * to this subscription again. You should avoid acknowledging messages until you have *finished*
 * processing them, so that in the event of a failure, you receive the message again.
 *
 * <p>If exactly-once delivery is enabled on the subscription, the {@link ApiFuture} returned by
 * {@link #ack()} and {@link #nack()} tracks the server acknowledgment outcome and completes
 * normally with an {@link AckResponse} value rather than failing with an exception on
 * server-rejected acknowledgments:
 *
 * <ul>
 *   <li>Only treat a message as settled when the future resolves to {@link AckResponse#SUCCESSFUL},
 *       which confirms the server accepted the acknowledgment and will not redeliver the message.
 *   <li>Transient server errors are retried internally by the subscriber. Permanent failures are
 *       not retried and complete the future immediately with {@link AckResponse#INVALID} (expired
 *       or invalid ack ID), {@link AckResponse#PERMISSION_DENIED}, {@link
 *       AckResponse#FAILED_PRECONDITION}, or {@link AckResponse#OTHER}, in which case the message
 *       is not settled and may be redelivered.
 * </ul>
 *
 * <p>If exactly-once delivery is NOT enabled on the subscription, the future completes immediately
 * with {@link AckResponse#SUCCESSFUL}. Because redeliveries are possible, processing code should be
 * idempotent.
 *
 * <p>When processing fails transiently, call {@link #nack()} explicitly so the message lease is
 * released immediately ({@code ModifyAckDeadline} with deadline 0) rather than being extended up to
 * the subscriber's maximum ack extension period (1 hour by default).
 */
@BetaApi(
    "This is a preview feature. For more details, see"
        + " https://cloud.google.com/pubsub/docs/exactly-once-delivery.")
public interface AckReplyConsumerWithResponse {
  /**
   * Acknowledges that the message has been successfully processed.
   *
   * <p>On exactly-once delivery subscriptions, await the returned future and check for {@link
   * AckResponse#SUCCESSFUL} before marking the message as settled. Permanent server errors complete
   * the future normally with {@link AckResponse#INVALID}, {@link AckResponse#PERMISSION_DENIED},
   * {@link AckResponse#FAILED_PRECONDITION}, or {@link AckResponse#OTHER} without retrying.
   *
   * @return a future that completes normally with the {@link AckResponse} status
   */
  ApiFuture<AckResponse> ack();

  /**
   * Signals that the message has not been successfully processed and releases its lease immediately
   * ({@code ModifyAckDeadline} with a zero deadline) so the service can redeliver it promptly
   * rather than extending the lease up to the maximum ack extension period.
   *
   * @return a future that completes normally with the {@link AckResponse} status
   */
  ApiFuture<AckResponse> nack();
}
