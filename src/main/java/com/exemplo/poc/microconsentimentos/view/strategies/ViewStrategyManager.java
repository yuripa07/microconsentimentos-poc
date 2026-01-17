package com.exemplo.poc.microconsentimentos.view.strategies;

import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ViewStrategyManager {

    private final List<ConsentViewStrategy> strategies;

    public String applyStrategy(ConsentDto consentDto, Model model) {
        // Encontra a primeira estratégia que suporta esse consentimento
        ConsentViewStrategy strategy = strategies.stream()
                .filter(s -> s.supports(consentDto))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Nenhuma estratégia de visualização encontrada para este consentimento"));

        // Aplica a preparação de dados específica daquela versão
        strategy.prepareModel(consentDto, model);

        // Retorna o nome da view correta
        return strategy.getViewName();
    }
}