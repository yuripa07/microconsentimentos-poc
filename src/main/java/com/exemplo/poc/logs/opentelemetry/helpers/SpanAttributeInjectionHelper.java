package com.exemplo.poc.logs.opentelemetry.helpers;
import io.opentelemetry.api.trace.Span;
public class SpanAttributeInjectionHelper {
    public static void setException(Span span, Exception e, String message) {}
}
