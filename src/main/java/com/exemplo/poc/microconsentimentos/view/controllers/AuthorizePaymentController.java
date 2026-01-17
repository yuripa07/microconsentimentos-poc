package com.exemplo.poc.microconsentimentos.view.controllers;

import com.exemplo.poc.logs.opentelemetry.helpers.SpanAttributeInjectionHelper;
import com.exemplo.poc.microconsentimentos.cache.staterequest.StateRequestCache;
import com.exemplo.poc.microconsentimentos.config.AuditEnum;
import com.exemplo.poc.microconsentimentos.domain.dtos.AuthorizationResultDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.PaymentInfoDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.UserDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.approvers.ApproverNameDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.approvers.ApproverResponseDto;
import com.exemplo.poc.microconsentimentos.domain.dtos.debtoraccount.DebtorDto;
import com.exemplo.poc.microconsentimentos.domain.enums.ErrorTypeEnum;
import com.exemplo.poc.microconsentimentos.domain.exceptions.GlobalExceptionHandler;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;
import com.exemplo.poc.microconsentimentos.domain.input.*;
import com.exemplo.poc.microconsentimentos.view.constants.RequestParamsConstants;
import com.exemplo.poc.microconsentimentos.view.controllers.base.BaseController;
import com.exemplo.poc.microconsentimentos.view.dtos.TokenAuthorizeDto;
import com.exemplo.poc.microconsentimentos.view.handlers.*;
import com.exemplo.poc.microconsentimentos.view.services.ModelBuildingService;
import com.exemplo.poc.microconsentimentos.view.utils.ModelTools;
import com.exemplo.poc.microconsentimentos.view.utils.DocumentMaskUtil;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.ConsentDto;
import com.exemplo.poc.openfinancetools.client.contracts.enums.ConsentRejectionReasonEnum;
import com.exemplo.poc.openfinancetools.infra.http.exceptions.InfrastructureFailureException;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.text.WordUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class AuthorizePaymentController extends BaseController {
    private static final String AVAILABLE_APPROVERS = "availableApprovers";
    private static final String SHOW_SELECTORS = "showSelectors";

    private final IUserService userService;
    private final IApproversService approversService;
    private final GlobalExceptionHandler globalExceptionHandler;
    private final IConsentRejectionService consentRejectionService;
    private final ModelBuildingService modelBuildingService;
    private final AuthorizationHandler authorizationHandler;
    private final ConsentRejectionHandler consentRejectionHandler;
    private final AccountSelectionHandler accountSelectionHandler;
    private final ErrorPageHandler errorPageHandler;

    public AuthorizePaymentController(StateRequestCache stateRequestCache,
                                      IConsentService consentService,
                                      IUserService userService,
                                      IApproversService approversService,
                                      GlobalExceptionHandler globalExceptionHandler,
                                      IConsentRejectionService consentRejectionService,
                                      ModelBuildingService modelBuildingService,
                                      AuthorizationHandler authorizationHandler,
                                      ConsentRejectionHandler consentRejectionHandler,
                                      AccountSelectionHandler accountSelectionHandler,
                                      ErrorPageHandler errorPageHandler,
                                      Tracer tracer) {
        super(stateRequestCache, consentService, tracer);
        this.userService = userService;
        this.approversService = approversService;
        this.globalExceptionHandler = globalExceptionHandler;
        this.consentRejectionService = consentRejectionService;
        this.modelBuildingService = modelBuildingService;
        this.authorizationHandler = authorizationHandler;
        this.consentRejectionHandler = consentRejectionHandler;
        this.accountSelectionHandler = accountSelectionHandler;
        this.errorPageHandler = errorPageHandler;
    }

    @GetMapping("/payment-authorization")
    public String paymentAuthorization(@RequestParam(name = "consent_id") String consentId,
                                       @RequestParam(name = "scope") String scope,
                                       @RequestParam(name = "user") String user,
                                       @RequestParam(name = "pcmok", required = false, defaultValue = "false") boolean pcmok,
                                       Model model) throws NegocioException {
        Span span = tracer.spanBuilder("payment-authorization-handler")
                .startSpan();
        ConsentDto consentDto = null;

        try (Scope scopeSpan = span.makeCurrent()) {
            span.setAttribute(AuditEnum.CONSENT_ID.toString(), consentId);
            consentDto = consentService.getConsent(consentId);
            ModelTools.addAttributesToModel(consentDto, model, "");

            modelBuildingService.addConsentContext(consentDto, model);

            String approvalDueDate = approversService.calculateApprovalDueDate(consentDto);
            model.addAttribute("approvalDueDate", approvalDueDate);

            PaymentInfoDto paymentInfo = consentService.getPaymentInfo(consentId);
            model.addAttribute(RequestParamsConstants.IS_SCHEDULED_PAYMENT_ATTRIBUTE, paymentInfo.isScheduledPayment());

            UserDto userDto = userService.getUserByIdentifier(user);
            model.addAttribute("codUsuario", userDto.getCodUsuario());

            String originalSolicitorDocument = consentDto.getLoggedUser().getIdentification();
            String loggedUserId = DocumentMaskUtil.maskCpf(originalSolicitorDocument);
            model.addAttribute("loggedUserId", loggedUserId);

            model.addAttribute("pcmok", pcmok);
            UserDto originalSolicitor = userService.getUserByIdentifier(
                    consentDto.getLoggedUser().getIdentification()
            );
            String payerNameFormatted = WordUtils.capitalizeFully(originalSolicitor.getNome());
            model.addAttribute("payerName", payerNameFormatted);

            List<DebtorDto> accounts = consentService.prepareDebtorAccountData(consentDto, user);

            if (accounts == null || accounts.isEmpty()) {
                return errorPageHandler.buildSuccessPageWithError(
                        model,
                        consentDto,
                        ErrorTypeEnum.INVALID_ACCOUNT_PERMISSION.getMessage(),
                        pcmok);
            }

            if (pcmok && consentDto.getDebtorAccount() != null) {
                return accountSelectionHandler.handlePcmokFlow(consentDto, accounts, model, pcmok);
            }

            return accountSelectionHandler.handleAccountSelection(accounts, consentDto, model);

        } catch (NegocioException e) {
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INVALID_ACCOUNT_PERMISSION.getMessage(),
                    pcmok);
        } catch (Exception e) {
            SpanAttributeInjectionHelper.setException(span, e, e.getMessage());
            globalExceptionHandler.handleException(e);
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INFRASTRUCTURE_ERROR.getMessage(),
                    pcmok);
        } finally {
            span.end();
        }
    }

    @GetMapping("/payment-authorization/select-account")
    @ResponseBody
    public ApproverResponseDto selectAccount(@RequestParam("consent_id") String consentId,
                                             @RequestParam("conta_debitada") String accountNumber) {
        Span span = tracer.spanBuilder("select-account-handler")
                .startSpan();

        try (Scope scopeSpan = span.makeCurrent()) {
            ConsentDto consentDto = this.consentService.getConsent(consentId);

            Model model = new ConcurrentModel();
            modelBuildingService.addApproversData(consentDto, accountNumber, model);

            ApproverResponseDto response = new ApproverResponseDto();
            response.setShowSelectors((Boolean) model.getAttribute(SHOW_SELECTORS));
            response.setAvailableApprovers((List<ApproverNameDto>) model.getAttribute(AVAILABLE_APPROVERS));
            span.setAttribute(RequestParamsConstants.DADOS_RESPONSE_SPAN_ATTRIBUTE, response.toJson());
            return response;
        } catch (NegocioException e) {
            globalExceptionHandler.handleException(e);
            return null;
        } catch (Exception e) {
            SpanAttributeInjectionHelper.setException(span, e, e.getMessage());
            globalExceptionHandler.handleException(e);
            return null;
        } finally {
            span.end();
        }
    }

    @PostMapping("/payment-authorization/reject")
    public String rejectConsent(@RequestParam String consentId,
                                @RequestParam String codUsuario,
                                @RequestParam(name = "pcmok", required = false, defaultValue = "false") boolean pcmok,
                                Model model) throws NegocioException {
        Span span = tracer.spanBuilder("reject-consent-handler")
                .startSpan();

        try (Scope scopeSpan = span.makeCurrent()) {
            String redirectUrl = this.consentRejectionService.rejectConsent(
                    consentId,
                    codUsuario,
                    ConsentRejectionReasonEnum.REJEITADO_USUARIO);

            return consentRejectionHandler.handleConsentRejection(redirectUrl, pcmok, model, consentId);

        } catch (NegocioException e) {
            ConsentDto consentDto = consentService.getConsent(consentId);
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INVALID_DATA.getMessage(),
                    pcmok);
        } catch (InfrastructureFailureException e) {
            ConsentDto consentDto = consentService.getConsent(consentId);
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INFRASTRUCTURE_ERROR.getMessage(),
                    pcmok);
        } finally {
            span.end();
        }
    }

    @PostMapping("/payment-authorization/authorize")
    public String authorizeConsent(@RequestBody TokenAuthorizeDto tokenAuthorizeDto,
                                   Model model,
                                   HttpServletResponse response) throws NegocioException {
        Span span = tracer.spanBuilder("authorize-consent-handler")
                .startSpan();
        span.setAttribute(AuditEnum.CONSENT_ID.toString(), tokenAuthorizeDto.consentId());

        try (Scope scopeSpan = span.makeCurrent()) {
            AuthorizationResultDto result = this.consentService.authorizeConsent(
                    tokenAuthorizeDto.consentId(),
                    tokenAuthorizeDto.codUsuario(),
                    tokenAuthorizeDto.accountNumber(),
                    tokenAuthorizeDto.approverId(),
                    tokenAuthorizeDto.pcmok());

            span.setAttribute(RequestParamsConstants.DADOS_CONSENTIMENTO_SPAN_ATTRIBUTE, result.toJson());

            if (!result.isSuccess()) {
                response.setStatus(HttpStatus.UNPROCESSABLE_ENTITY.value());
                return authorizationHandler.handleAuthorizationError(result, tokenAuthorizeDto, model);
            }

            response.setStatus(HttpStatus.CREATED.value());
            return authorizationHandler.handleAuthorizationSuccess(result, tokenAuthorizeDto, model);

        } catch (NegocioException e) {
            globalExceptionHandler.handleException(e);
            ConsentDto consentDto = consentService.getConsent(tokenAuthorizeDto.consentId());
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INFRASTRUCTURE_ERROR.getMessage(),
                    false);
        } catch (Exception e) {
            SpanAttributeInjectionHelper.setException(span, e, e.getMessage());
            globalExceptionHandler.handleException(e);
            ConsentDto consentDto = consentService.getConsent(tokenAuthorizeDto.consentId());
            return errorPageHandler.buildSuccessPageWithError(
                    model,
                    consentDto,
                    ErrorTypeEnum.INFRASTRUCTURE_ERROR.getMessage(),
                    tokenAuthorizeDto.pcmok());
        } finally {
            span.end();
        }
    }
}