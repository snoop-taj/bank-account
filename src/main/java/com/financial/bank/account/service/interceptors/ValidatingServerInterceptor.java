package com.financial.bank.account.service.interceptors;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import java.util.Map;
import java.util.Set;

import com.financial.bank.account.service.exception.ValidationExceptions;
import io.envoyproxy.pgv.ValidationException;
import io.envoyproxy.pgv.ValidatorIndex;
import io.grpc.*;
import lombok.AllArgsConstructor;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.hibernate.validator.internal.engine.path.PathImpl;

/**
 * {@code ValidatingServerInterceptor} is a gRPC {@code ServerInterceptor} that validates inbound gRPC messages before
 * processing. Non-compliant messages result in an {@code INVALID_ARGUMENT} status response.
 */
@AllArgsConstructor
public class ValidatingServerInterceptor implements ServerInterceptor {
    private final ValidatorIndex index;

//    public ValidatingServerInterceptor(ValidatorIndex index) {
//        this.index = index;
//    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call, Metadata headers, ServerCallHandler<ReqT, RespT> next) {
        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT>(next.startCall(call, headers)) {

            // Implementations are free to block for extended periods of time. Implementations are not
            // required to be thread-safe.
            private boolean aborted = false;

            @Override
            public void onMessage(ReqT message) {
                try {
                    index.validatorFor(message.getClass()).assertValid(message);
                    super.onMessage(message);
                } catch (ValidationException ex) {
                    var violation = ConstraintViolationImpl.forBeanValidation(ex.getReason(), Map.of(ex.getField(), ex.getMessage()),  Map.of(ex.getField(), ex.getMessage()), ex.getReason(), null, null, null, null,
                        PathImpl.createPathFromString(ex.getField()), null, null);
//                    throw new ConstraintViolationException(Set.of(violation));
//                    var status = Status.INVALID_ARGUMENT
//                        .withCause(new ConstraintViolationException(Set.of(violation)))
//                        .withDescription(ex.getMessage());
                    StatusRuntimeException status = ValidationExceptions.asStatusRuntimeException(ex);
                    aborted = true;
//                    call.close(status, headers);
                    call.close(status.getStatus(), status.getTrailers());
                }
            }

            @Override
            public void onHalfClose() {
                if (!aborted) {
                    super.onHalfClose();
                }
            }
        };
    }
}