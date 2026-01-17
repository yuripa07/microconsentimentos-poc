package com.exemplo.poc.microconsentimentos.view.strategies;

import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import org.springframework.ui.Model;

public interface ConsentViewStrategy {
    /**
     * Define se essa estratégia deve ser aplicada ao consentimento atual.
     */
    boolean supports(ConsentDto consentDto);

    /**
     * Retorna o caminho do template HTML (ex: "pages/v4/payment-summary").
     */
    String getViewName();

    /**
     * Popula o Model apenas com os dados necessários para essa visualização específica.
     */
    void prepareModel(ConsentDto consentDto, Model model);
}