/*
 * Copyright 2017 Google LLC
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
 * Accepts a fire-and-forget reply, sending it to the service without exposing the server
 * acknowledgment response.
 *
 * <p>For subscriptions with exactly-once delivery enabled where server confirmation is required
 * before treating a message as settled, use {@link AckReplyConsumerWithResponse} via {@link
 * MessageReceiverWithAckResponse}.
 */
public interface AckReplyConsumer {
  /**
   * Acknowledges that the message has been successfully processed. The service will not send the
   * message again.
   *
   * <p>This call is fire-and-forget and discards server acknowledgment failures; it cannot confirm
   * settlement on exactly-once delivery subscriptions.
   */
  void ack();

  /**
   * Signals that the message has not been successfully processed. The service should resend the
   * message.
   *
   * <p>Calling {@code nack()} sends a {@code ModifyAckDeadline} request with a zero deadline so the
   * message lease is released immediately for prompt redelivery, rather than being extended up to
   * the subscriber's maximum ack extension period (1 hour by default).
   */
  void nack();
}
