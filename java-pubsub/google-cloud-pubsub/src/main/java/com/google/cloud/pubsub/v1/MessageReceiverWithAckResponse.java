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

import com.google.pubsub.v1.PubsubMessage;

/**
 * Receives messages from a {@link Subscriber} along with an {@link AckReplyConsumerWithResponse}
 * that exposes server acknowledgment results.
 *
 * <p>Use this interface instead of {@link MessageReceiver} on subscriptions with exactly-once
 * delivery enabled so the receiver can await the {@link com.google.api.core.ApiFuture} returned by
 * {@link AckReplyConsumerWithResponse#ack()} and verify {@link AckResponse#SUCCESSFUL} before
 * treating a message as settled.
 */
public interface MessageReceiverWithAckResponse {
  /**
   * Called when a message is received by the subscriber. The implementation must arrange for {@link
   * AckReplyConsumerWithResponse#ack()} or {@link AckReplyConsumerWithResponse#nack()} to be called
   * after processing the {@code message}.
   *
   * <p>On exactly-once delivery subscriptions, the {@link com.google.api.core.ApiFuture} returned
   * by {@code ack()} completes normally with an {@link AckResponse} status rather than throwing an
   * exception for server-rejected acknowledgments; treat the message as settled only when the
   * result is {@link AckResponse#SUCCESSFUL} (permanent errors complete immediately with {@link
   * AckResponse#INVALID}, {@link AckResponse#PERMISSION_DENIED}, {@link
   * AckResponse#FAILED_PRECONDITION}, or {@link AckResponse#OTHER}). On transient processing
   * failures, call {@code nack()} explicitly to release the message lease immediately instead of
   * letting the subscriber extend it up to the maximum ack extension period.
   *
   * @param message the received Pub/Sub message
   * @param consumer consumer used to acknowledge or nack the message and inspect the server
   *     response
   */
  void receiveMessage(PubsubMessage message, AckReplyConsumerWithResponse consumer);
}
