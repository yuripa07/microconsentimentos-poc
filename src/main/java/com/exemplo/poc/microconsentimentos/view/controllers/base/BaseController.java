package com.exemplo.poc.microconsentimentos.view.controllers.base;
import com.exemplo.poc.microconsentimentos.cache.staterequest.StateRequestCache;
import com.exemplo.poc.microconsentimentos.domain.input.IConsentService;
import io.opentelemetry.api.trace.Tracer;

public abstract class BaseController {
    protected final StateRequestCache stateRequestCache;
    protected final IConsentService consentService;
    protected final Tracer tracer;

    public BaseController(StateRequestCache stateRequestCache, IConsentService consentService, Tracer tracer) {
        this.stateRequestCache = stateRequestCache;
        this.consentService = consentService;
        this.tracer = tracer;
    }
}