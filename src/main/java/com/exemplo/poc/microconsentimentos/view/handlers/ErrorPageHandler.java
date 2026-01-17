package com.exemplo.poc.microconsentimentos.view.handlers;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
@Component
public class ErrorPageHandler {
    public String buildSuccessPageWithError(Model model, ConsentDto consentDto, String error, boolean pcmok) {
        return "erro";
    }
}