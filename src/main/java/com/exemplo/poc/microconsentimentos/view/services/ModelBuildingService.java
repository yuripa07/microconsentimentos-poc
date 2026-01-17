package com.exemplo.poc.microconsentimentos.view.services;

import com.exemplo.poc.microconsentimentos.domain.dtos.debtoraccount.DebtorDto;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;

@Service
public class ModelBuildingService {

    public void addConsentContext(ConsentDto dto, Model model) {
        // --- CORREÇÃO DO ERRO 500 ---
        // Injetamos valores padrão (false) para o Thymeleaf não quebrar
        // ao tentar fazer operações lógicas com nulos.

        model.addAttribute("isRecurringConsent", false);
        model.addAttribute("hasSweepingConfiguration", false);
        model.addAttribute("hasAutomaticConfiguration", false);
        model.addAttribute("isPaymentConsent", true); // Vamos simular que é um Pagamento normal
        model.addAttribute("isPaymentConsentV5", false);

        // Outras variáveis que podem ser necessárias para evitar nulos na tela
        model.addAttribute("creationDateTime", "2024-01-01");
        model.addAttribute("expirationDateTime", "2024-01-02");
        model.addAttribute("creditors", new ArrayList<>()); // Lista vazia de credores
    }

    public void addApproversData(ConsentDto dto, String acc, Model model) {
        // Mock de aprovadores
        model.addAttribute("showSelectors", false);
        model.addAttribute("availableApprovers", new ArrayList<>());
    }

    public void addOwnerData(DebtorDto dto, Model model, boolean mask) {
        model.addAttribute("owner_name", dto.ownerName());
        model.addAttribute("owner_identification", dto.ownerDocument());
    }

    public void addCompleteConsentInfo(ConsentDto dto, Model model) {
        // Método auxiliar vazio por enquanto
    }

    public void addPaymentInfo(String id, Model model) {
        // Método auxiliar vazio por enquanto
    }
}