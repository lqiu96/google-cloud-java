/*
 * Copyright 2017 Google LLC
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *     * Redistributions of source code must retain the above copyright
 * notice, this list of conditions and the following disclaimer.
 *     * Redistributions in binary form must reproduce the above
 * copyright notice, this list of conditions and the following disclaimer
 * in the documentation and/or other materials provided with the
 * distribution.
 *     * Neither the name of Google LLC nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
 * LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
 * A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
 * OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
 * SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
 * LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
 * DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
 * THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.google.api.gax.longrunning;

import com.google.api.core.ApiFuture;
import com.google.api.gax.retrying.RetryingFuture;
import java.util.concurrent.ExecutionException;
import org.jspecify.annotations.NullMarked;

/**
 * Thread-safe {@link ApiFuture} representing an asynchronous Google API long-running operation
 * polled periodically by a {@link com.google.api.gax.retrying.TimedRetryAlgorithm} (typically
 * {@link OperationTimedPollAlgorithm}).
 *
 * <ul>
 *   <li><b>Waiting for results:</b> {@link #get()} blocks until the remote operation finishes and
 *       wraps server or transport failures in {@link ExecutionException} (usually with an {@link
 *       com.google.api.gax.rpc.ApiException} cause). Attach non-blocking listeners with {@link
 *       com.google.api.core.ApiFutures#addCallback}.
 *   <li><b>Polling timeouts:</b> If client-side polling exceeds its configured total timeout or max
 *       attempts, {@link #get()} throws {@link java.util.concurrent.CancellationException} while
 *       the remote operation keeps running on the server. See <a
 *       href="https://docs.cloud.google.com/java/docs/long-running-operations#lro_timeouts">LRO
 *       timeouts</a>.
 *   <li><b>Cancellation:</b> Calling {@link #cancel(boolean)} or letting {@link #get(long,
 *       java.util.concurrent.TimeUnit)} time out only stops local polling or waiting. To request
 *       server-side cancellation, call {@link
 *       com.google.api.gax.rpc.OperationCallable#cancel(String,
 *       com.google.api.gax.rpc.ApiCallContext)} or {@code cancelOperation} on the service's {@code
 *       OperationsClient}.
 * </ul>
 *
 * @see OperationTimedPollAlgorithm
 * @see com.google.api.gax.rpc.OperationCallSettings
 * @see com.google.api.gax.rpc.OperationCallable
 * @see <a href="https://docs.cloud.google.com/java/docs/long-running-operations">Manage
 *     long-running operations</a>
 * @see <a href="https://google.aip.dev/151">AIP-151: Long-running operations</a>
 */
@NullMarked
public interface OperationFuture<ResponseT, MetadataT> extends ApiFuture<ResponseT> {
  /**
   * Returns the resource name of the operation from the initial RPC response (or the first poll
   * response for a resumed operation). Blocks only until that initial response arrives, not until
   * the long-running work finishes.
   *
   * <p>The returned name can be persisted and passed to {@link
   * com.google.api.gax.rpc.OperationCallable#resumeFutureCall} or {@link
   * com.google.api.gax.rpc.OperationCallable#cancel(String)}.
   */
  String getName() throws InterruptedException, ExecutionException;

  /**
   * Returns the {@link OperationSnapshot} future for the initial RPC that started this operation
   * (or the first poll RPC when resumed via {@link
   * com.google.api.gax.rpc.OperationCallable#resumeFutureCall}). Completes as soon as that RPC
   * returns, even while the remote operation is still running.
   */
  ApiFuture<OperationSnapshot> getInitialFuture();

  /**
   * Returns the {@link RetryingFuture} that polls {@link OperationSnapshot} until the remote
   * operation completes or polling stops.
   */
  RetryingFuture<OperationSnapshot> getPollingFuture();

  /**
   * Peeks at the metadata of the operation tracked by this {@link OperationFuture}. If the initial
   * future hasn't completed yet this method returns {@code null}, otherwise it returns the latest
   * metadata returned from the server (i.e. either initial call metadata or the metadata received
   * from the latest completed poll iteration).
   *
   * <p>If not {@code null}, the returned result is guaranteed to be an already completed future, so
   * {@link ApiFuture#isDone()} will always be {@code true} and {@link ApiFuture#get()} will always
   * be non-blocking.
   *
   * <p>Note, some APIs may return {@code null} in metadata response message. In such cases this
   * method may return a non-null future whose {@code get()} method will return {@code null}. This
   * behavior is API specific and should be considered a valid case, which indicates that the recent
   * poll request has completed, but no specific metadata was provided by the server (i.e. most
   * probably providing metadata for an intermediate result is not supported by the server).
   *
   * <p>This method should be used to check operation progress without blocking current thread.
   * Since this method returns metadata from the latest completed poll, it is potentially slightly
   * stale compared to the most recent data. To get the most recent data and/or get notified when
   * the current scheduled poll request completes use the {@link #getMetadata()} method instead.
   *
   * <p>If this operation future is completed, this method always returns the metadata from the last
   * poll request (which completed the operation future).
   *
   * <p>If this operation future failed, this method may (depending on the failure type) return a
   * non-failing future, representing the metadata from the last poll request (which failed the
   * operation future).
   *
   * <p>If this operation future was cancelled, this method returns a canceled metadata future as
   * well.
   *
   * <p>In general this method behaves similarly to {@link RetryingFuture#peekAttemptResult()}.
   */
  ApiFuture<MetadataT> peekMetadata();

  /**
   * Gets the metadata of the operation tracked by this {@link OperationFuture}. This method returns
   * the current poll metadata result (or the initial call metadata if it hasn't completed yet). The
   * returned future completes once the current scheduled poll request (or the initial request if it
   * hasn't completed yet) is executed and response is received from the server. The time when the
   * polling request is executed is determined by the underlying polling algorithm.
   *
   * <p>Adding direct executor (same thread) callbacks to the future returned by this method is
   * strongly not recommended, since the future is resolved under retrying future's internal lock
   * and may affect the operation polling process. Adding separate thread callbacks is ok.
   *
   * <p>Note, some APIs may return {@code null} in metadata response message. In such cases this
   * method may return a non-null future whose {@code get()} method will return {@code null}. This
   * behavior is API specific and should be considered a valid case, which indicates that the recent
   * poll request has completed, but no specific metadata was provided by the server. (i.e. most
   * probably providing metadata for an intermediate result is not supported by the server).
   *
   * <p>In most cases this method returns a future which is not completed yet, so calling {@link
   * ApiFuture#get()} is a potentially blocking operation. To get metadata without blocking the
   * current thread use the {@link #peekMetadata()} method instead.
   *
   * <p>If this operation future is completed, this method always returns the metadata from the last
   * poll request (which completed the operation future).
   *
   * <p>If this operation future failed, this method may (depending on the failure type) return a
   * non-failing future, representing the metadata from the last poll request (which failed the
   * operation future).
   *
   * <p>If this operation future was cancelled, this method returns a canceled metadata future as
   * well.
   *
   * <p>In general this method behaves similarly to {@link RetryingFuture#getAttemptResult()}.
   */
  ApiFuture<MetadataT> getMetadata();
}
