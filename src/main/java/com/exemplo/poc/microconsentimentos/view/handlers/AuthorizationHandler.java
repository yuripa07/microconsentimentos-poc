package com.exemplo.poc.microconsentimentos.view.handlers;
import com.exemplo.poc.microconsentimentos.domain.dtos.AuthorizationResultDto;
import com.exemplo.poc.microconsentimentos.view.dtos.TokenAuthorizeDto;
import org.springframework.stereotype.Component;
import org.springframework.ui.Model;
@Component
public class AuthorizationHandler {
    public String handleAuthorizationError(AuthorizationResultDto result, TokenAuthorizeDto token, Model model) { return "erro"; }
    public String handleAuthorizationSuccess(AuthorizationResultDto result, TokenAuthorizeDto token, Model model) { return "sucesso"; }
}