package com.exemplo.poc.microconsentimentos.view.strategies;

import com.exemplo.poc.microconsentimentos.view.services.ModelBuildingService;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
@RequiredArgsConstructor
public class PaymentV4Strategy implements ConsentViewStrategy {

    private final ModelBuildingService modelBuildingService;

    @Override
    public boolean supports(ConsentDto consentDto) {
        // Se NÃO começar com urn:recurring, é pagamento V4
        return consentDto.getConsentId() == null || consentDto.getConsentId().contains("v4");
    }

    @Override
    public String getViewName() {
        return "pages/v4/payment-summary";
    }

    @Override
    public void prepareModel(ConsentDto consentDto, Model model) {
        // Aqui chamamos métodos específicos do ModelBuildingService
        // ou fazemos a lógica direta aqui, isolando da V2.

        model.addAttribute("isPaymentConsent", true);
        model.addAttribute("pageTitle", "Resumo da Transação");

        // Popula dados comuns
        modelBuildingService.addConsentContext(consentDto, model);
        modelBuildingService.addCompleteConsentInfo(consentDto, model);
    }
}