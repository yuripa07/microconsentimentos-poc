package com.exemplo.poc.microconsentimentos.domain.input;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.openfinancetools.client.contracts.enums.ConsentRejectionReasonEnum;
public interface IConsentRejectionService {
    String rejectConsent(String consentId, String codUsuario, ConsentRejectionReasonEnum reason) throws NegocioException;
}
