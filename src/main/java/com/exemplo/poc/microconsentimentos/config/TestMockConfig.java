package com.exemplo.poc.microconsentimentos.config;

import com.exemplo.poc.microconsentimentos.domain.dtos.AuthorizationResultDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.PaymentInfoDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.UserDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.debtoraccount.DebtorDto;
import com.exemplo.poc.microconsentimentos.domain.exceptions.GlobalExceptionHandler;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.microconsentimentos.domain.input.*;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.DebtorAccountDto;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.LoggedUserDto;
import com.exemplo.poc.openfinancetools.client.contracts.enums.ConsentRejectionReasonEnum;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Collections;
import java.util.List;

@Configuration
public class TestMockConfig {

    @Bean
    public Tracer tracer() {
        return new Tracer() {
            @Override
            public SpanBuilder spanBuilder(String s) {
                return new NoOpSpanBuilder();
            }
        };
    }

    @Bean
    @Primary
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @Primary
    public IUserService userService() {
        return identifier -> {
            UserDto u = new UserDto();
            u.setCodUsuario("USER_123");
            u.setNome("João da Silva");
            return u;
        };
    }

    @Bean
    @Primary
    public IApproversService approversService() {
        return consentDto -> "2026-12-31";
    }

    @Bean
    @Primary
    public IConsentRejectionService consentRejectionService() {
        return (id, user, reason) -> "http://redirect-url.com";
    }

    @Bean
    @Primary
    public IConsentService consentService() {
        return new IConsentService() {
            // ATUALIZADO: Adicionado throws NegocioException
            @Override
            public ConsentDto getConsent(String consentId) throws NegocioException {
                ConsentDto dto = new ConsentDto();
                dto.setConsentId(consentId);
                LoggedUserDto user = new LoggedUserDto();
                user.setIdentification("11122233344");
                dto.setLoggedUser(user);
                DebtorAccountDto account = new DebtorAccountDto();
                account.setNumber("12345-6");
                dto.setDebtorAccount(account);
                dto.setCreationDateTime("2024-01-01T10:00:00");
                dto.setOrganisationName("Banco Teste S.A.");
                return dto;
            }

            @Override
            public PaymentInfoDto getPaymentInfo(String consentId) {
                return new PaymentInfoDto(false);
            }

            @Override
            public List<DebtorDto> prepareDebtorAccountData(ConsentDto consentDto, String user) {
                return Collections.singletonList(
                        new DebtorDto("12345678", "Banco Teste", "12345-6", "João da Silva", "111.222.333-44")
                );
            }

            @Override
            public AuthorizationResultDto authorizeConsent(String a, String b, String c, String d, boolean e) {
                AuthorizationResultDto res = new AuthorizationResultDto();
                res.setSuccess(true);
                return res;
            }
        };
    }

    static class NoOpSpanBuilder implements SpanBuilder {
        @Override public Span startSpan() { return Span.getInvalid(); }
        @Override public SpanBuilder setParent(Context c) { return this; }
        @Override public SpanBuilder setNoParent() { return this; }
        @Override public SpanBuilder addLink(io.opentelemetry.api.trace.SpanContext c) { return this; }
        @Override public SpanBuilder addLink(io.opentelemetry.api.trace.SpanContext c, io.opentelemetry.api.common.Attributes a) { return this; }
        @Override public SpanBuilder setAttribute(String k, String v) { return this; }
        @Override public SpanBuilder setAttribute(String k, long v) { return this; }
        @Override public SpanBuilder setAttribute(String k, double v) { return this; }
        @Override public SpanBuilder setAttribute(String k, boolean v) { return this; }
        @Override public SpanBuilder setAttribute(io.opentelemetry.api.common.AttributeKey k, Object v) { return this; }
        @Override public SpanBuilder setSpanKind(io.opentelemetry.api.trace.SpanKind k) { return this; }
        @Override public SpanBuilder setStartTimestamp(long l, java.util.concurrent.TimeUnit u) { return this; }
        @Override public SpanBuilder setStartTimestamp(java.time.Instant i) { return this; }
    }
}