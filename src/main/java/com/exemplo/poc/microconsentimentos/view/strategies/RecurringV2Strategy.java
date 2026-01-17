package com.exemplo.poc.microconsentimentos.view.strategies;

import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

@Component
public class RecurringV2Strategy implements ConsentViewStrategy {

    @Override
    public boolean supports(ConsentDto consentDto) {
        // Vamos simular: se o ID do consentimento começar com "urn:recurring", é V2.
        return consentDto.getConsentId() != null && consentDto.getConsentId().contains("v2");
    }

    @Override
    public String getViewName() {
        return "pages/v2/recurring-summary";
    }

    @Override
    public void prepareModel(ConsentDto consentDto, Model model) {
        model.addAttribute("isRecurringConsent", true);
        model.addAttribute("pageTitle", "Pix Automático");
        model.addAttribute("periodicidade", "Mensal");
        // Não adicionamos dados de pagamento único aqui, mantendo o contexto limpo
    }
}