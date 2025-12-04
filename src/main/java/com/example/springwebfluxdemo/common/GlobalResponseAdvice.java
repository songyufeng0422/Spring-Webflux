package com.example.springwebfluxdemo.common;

import org.springframework.core.MethodParameter;
import org.springframework.core.ReactiveAdapterRegistry;
import org.springframework.http.codec.HttpMessageWriter;
import org.springframework.web.reactive.HandlerResult;
import org.springframework.web.reactive.accept.RequestedContentTypeResolver;
import org.springframework.web.reactive.result.method.annotation.ResponseBodyResultHandler;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Global response advice
 * Wraps all controller responses in Result<T>
 */
public class GlobalResponseAdvice extends ResponseBodyResultHandler {

    private static final MethodParameter RETURN_TYPE_MONO_RESULT;

    static {
        try {
            RETURN_TYPE_MONO_RESULT = new MethodParameter(
                    GlobalResponseAdvice.class.getDeclaredMethod("methodForParams"), -1);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public GlobalResponseAdvice(List<HttpMessageWriter<?>> writers,
                                 RequestedContentTypeResolver resolver,
                                 ReactiveAdapterRegistry registry) {
        super(writers, resolver, registry);
        setOrder(90);
    }

    private static Mono<Result<Object>> methodForParams() {
        return Mono.empty();
    }

    @Override
    public boolean supports(HandlerResult result) {
        MethodParameter returnType = result.getReturnTypeSource();
        Class<?> parameterType = returnType.getParameterType();

        // Skip if already Result type
        if (Result.class.isAssignableFrom(parameterType)) {
            return false;
        }

        return super.supports(result);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Mono<Void> handleResult(ServerWebExchange exchange, HandlerResult result) {
        Object body = result.getReturnValue();

        if (body instanceof Mono) {
            Mono<?> monoBody = (Mono<?>) body;
            Mono<Result<Object>> wrappedBody = monoBody
                    .map(data -> Result.success(data))
                    .defaultIfEmpty(Result.success(null));

            return writeBody(wrappedBody, RETURN_TYPE_MONO_RESULT, exchange);
        } else if (body instanceof Flux) {
            Flux<?> fluxBody = (Flux<?>) body;
            Mono<Result<Object>> wrappedBody = fluxBody
                    .collectList()
                    .map(data -> Result.success(data));

            return writeBody(wrappedBody, RETURN_TYPE_MONO_RESULT, exchange);
        }

        return super.handleResult(exchange, result);
    }
}
