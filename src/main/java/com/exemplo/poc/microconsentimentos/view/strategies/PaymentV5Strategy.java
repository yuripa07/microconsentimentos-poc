package com.exemplo.poc.microconsentimentos.view.strategies;

import com.exemplo.poc.microconsentimentos.view.services.ModelBuildingService;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
@RequiredArgsConstructor
public class PaymentV5Strategy implements ConsentViewStrategy {

    private final ModelBuildingService modelBuildingService;

    @Override
    public boolean supports(ConsentDto consentDto) {
        // Simulação: Se o ID tiver "sweeping", é V5
        return consentDto.getConsentId() != null && consentDto.getConsentId().contains("v5");
    }

    @Override
    public String getViewName() {
        return "pages/v5/payment-summary";
    }

    @Override
    public void prepareModel(ConsentDto consentDto, Model model) {
        model.addAttribute("pageTitle", "Transferência Inteligente");
        model.addAttribute("hasSweepingConfiguration", true);
        model.addAttribute("isRecurringConsent", true);

        // Aqui você chamaria métodos específicos para calcular limites V5
        // ex: modelBuildingService.addSweepingLimits(consentDto, model);

        // Populamos dados dummy de limites para aparecer na tela
        model.addAttribute("globalLimit", "R$ 50.000,00");
        model.addAttribute("dailyLimit", "R$ 5.000,00");

        modelBuildingService.addConsentContext(consentDto, model);
        modelBuildingService.addCompleteConsentInfo(consentDto, model);
    }
}