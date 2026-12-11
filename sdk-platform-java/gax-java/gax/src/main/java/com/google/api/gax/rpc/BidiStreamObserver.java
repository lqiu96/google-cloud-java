/*
 * Copyright 2018 Google LLC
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
package com.google.api.gax.rpc;

import org.jspecify.annotations.NullMarked;

/**
 * Combines {@link ResponseObserver} and {@link ClientStreamReadyObserver} for bidirectional
 * streaming calls via {@link BidiStreamingCallable#call(com.google.api.gax.rpc.BidiStreamObserver)
 * BidiStreamingCallable.call} when outbound flow control (backpressure) is needed.
 *
 * <p>If you do not need outbound readiness callbacks, prefer {@link
 * com.google.api.gax.rpc.BidiStreamingCallable#splitCall(com.google.api.gax.rpc.ResponseObserver)
 * BidiStreamingCallable.splitCall} for asynchronous calls or {@link BidiStreamingCallable#call()}
 * for blocking iteration.
 *
 * @param <RequestT> the type of each request message
 * @param <ResponseT> the type of each response message
 */
@NullMarked
public interface BidiStreamObserver<RequestT, ResponseT>
    extends ResponseObserver<ResponseT>, ClientStreamReadyObserver<RequestT> {}
