package com.exemplo.poc.microconsentimentos.domain.input;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
public interface IApproversService {
    String calculateApprovalDueDate(ConsentDto consentDto) throws NegocioException;
}
