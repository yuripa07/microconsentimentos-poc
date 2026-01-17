package com.exemplo.poc.microconsentimentos.view.handlers;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
@Component
public class ConsentRejectionHandler {
    public String handleConsentRejection(String url, boolean pcmok, Model model, String consentId) { return "redirect:" + url; }
}