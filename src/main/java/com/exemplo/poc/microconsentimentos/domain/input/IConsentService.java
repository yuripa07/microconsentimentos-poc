package com.exemplo.poc.microconsentimentos.domain.input;

import com.exemplo.poc.microconsentimentos.domain.dtos.AuthorizationResultDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.PaymentInfoDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.debtoraccount.DebtorDto;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import java.util.List;

public interface IConsentService {
    // AQUI ESTAVA O PROBLEMA: Faltava o "throws NegocioException"
    ConsentDto getConsent(String consentId) throws NegocioException;

    PaymentInfoDto getPaymentInfo(String consentId);

    List<DebtorDto> prepareDebtorAccountData(ConsentDto consentDto, String user);

    AuthorizationResultDto authorizeConsent(String consentId, String codUsuario, String accountNumber, String approverId, boolean pcmok) throws NegocioException;
}