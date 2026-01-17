package com.exemplo.poc.microconsentimentos.view.handlers;

import com.exemplo.poc.microconsentimentos.domain.dtos.debtoraccount.DebtorDto;
import com.exemplo.poc.microconsentimentos.domain.enums.ErrorTypeEnum;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.microconsentimentos.domain.output.IConsentReturnConstants;
import com.exemplo.poc.microconsentimentos.view.constants.RequestParamsConstants;
import com.exemplo.poc.microconsentimentos.view.services.ModelBuildingService;
import com.exemplo.poc.microconsentimentos.view.strategies.ViewStrategyManager;
import com.exemplo.poc.microconsentimentos.view.utils.DocumentMaskUtil;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import io.opentelemetry.api.trace.Span;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AccountSelectionHandler {

    private final IConsentReturnConstants consentReturnConstants;
    private final ModelBuildingService modelBuildingService;
    private final ErrorPageHandler errorPageHandler;
    private final ViewStrategyManager viewStrategyManager;

    public String handleAccountSelection(List<DebtorDto> accounts,
                                         ConsentDto consentDto,
                                         Model model) throws NegocioException {
        Span span = Span.current();

        model.addAttribute(RequestParamsConstants.SHOW_AUTHORIZE_BUTTON_ATTRIBUTE, Boolean.FALSE);

        if (accounts.size() == 1) {
            DebtorDto selectedAccount = accounts.getFirst();
            model.addAttribute(RequestParamsConstants.CONTA_SELECIONADA_ATTRIBUTE, selectedAccount);
            model.addAttribute(RequestParamsConstants.SHOW_AUTHORIZE_BUTTON_ATTRIBUTE, true);

            modelBuildingService.addApproversData(consentDto, selectedAccount.number(), model);

            boolean shouldMask = (Boolean) model.asMap().getOrDefault("isRecurringConsent", false);

            modelBuildingService.addOwnerData(selectedAccount, model, shouldMask);
            modelBuildingService.addCompleteConsentInfo(consentDto, model);

            span.addEvent("Single account selected automatically");
            span.setAttribute("accountNumber", selectedAccount.number());

//            return consentReturnConstants.getSuccessPage();
            return viewStrategyManager.applyStrategy(consentDto, model);
        }

        boolean shouldMaskAccounts = (Boolean) model.asMap().getOrDefault("isRecurringConsent", false);

        List<DebtorDto> maskedAccounts = accounts.stream()
                .map(account -> new DebtorDto(
                        account.ispb(),
                        account.issuer(),
                        account.number(),
                        account.ownerName(),
                        DocumentMaskUtil.maskDocument(account.ownerDocument(), shouldMaskAccounts)
                ))
                .toList();

        model.addAttribute(RequestParamsConstants.CONTAS_DISPONIVEIS_ATTRIBUTE, maskedAccounts);
        model.addAttribute(RequestParamsConstants.SHOW_SAVE_BUTTON_ATTRIBUTE, true);

        modelBuildingService.addCompleteConsentInfo(consentDto, model);

        span.addEvent("Multiple accounts available for selection");
        span.setAttribute("accountCount", accounts.size());

//        return consentReturnConstants.getSuccessPage();
        return viewStrategyManager.applyStrategy(consentDto, model);
    }

    public String handlePcmokFlow(ConsentDto consentDto,
                                  List<DebtorDto> accounts,
                                  Model model,
                                  boolean pcmok) throws NegocioException {
        Span span = Span.current();

        String consentAccountNumber = consentDto.getDebtorAccount().getNumber();
        boolean accountIsValid = accounts.stream()
                .anyMatch(account -> account.number().equals(consentAccountNumber));

        if (!accountIsValid) {
            span.addEvent("PCMOK flow - Invalid account");
            span.setAttribute("requestedAccount", consentAccountNumber);
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INVALID_ACCOUNT_PERMISSION.getMessage(),
                    pcmok);
        }

        DebtorDto selectedAccount = accounts.stream()
                .filter(account -> account.number().equals(consentAccountNumber))
                .findFirst()
                .orElseThrow(() -> new NegocioException("Conta não encontrada"));

        model.addAttribute(RequestParamsConstants.CONTA_SELECIONADA_ATTRIBUTE, selectedAccount);
        model.addAttribute(RequestParamsConstants.SHOW_AUTHORIZE_BUTTON_ATTRIBUTE, true);
        model.addAttribute(RequestParamsConstants.SHOW_SELECTORS_ATTRIBUTE, false);

        boolean shouldMask = (Boolean) model.asMap().getOrDefault("isRecurringConsent", false);

        modelBuildingService.addOwnerData(selectedAccount, model, shouldMask);
        modelBuildingService.addConsentContext(consentDto, model);
        modelBuildingService.addPaymentInfo(consentDto.getConsentId(), model);

        span.addEvent("PCMOK flow - Account validated and selected");
        span.setAttribute("selectedAccount", selectedAccount.number());

        return viewStrategyManager.applyStrategy(consentDto, model);
    }
}