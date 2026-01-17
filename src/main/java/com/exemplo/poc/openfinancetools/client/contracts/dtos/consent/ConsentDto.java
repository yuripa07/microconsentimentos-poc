package com.exemplo.poc.openfinancetools.client.contracts.dtos.consent;
import lombok.Data;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.consentpayment.ScheduleDto;

@Data
public class ConsentDto {
    private String consentId;
    private LoggedUserDto loggedUser;
    private DebtorAccountDto debtorAccount;
    // Campos ficticios para popular o model
    private String creationDateTime;
    private String expirationDateTime;
    private String organisationName;
}
