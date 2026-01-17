package com.exemplo.poc.microconsentimentos.view.adapters;

import com.exemplo.poc.microconsentimentos.domain.output.IConsentReturnConstants;
import com.exemplo.poc.microconsentimentos.view.constants.PageConstants;
import org.springframework.stereotype.Component;

@Component
public class ConsentReturnConstantsAdapter implements IConsentReturnConstants {
    @Override
    public String getErrorPage() {
        return PageConstants.ERROR_PAGE;
    }

    @Override
    public String getLoginPage() {
        return PageConstants.LOGIN_PAGE;
    }

    @Override
    public String getSuccessPage() {
        return PageConstants.SUCCESS_PAGE;
    }

    @Override
    public String getProcessingPage() {
        return PageConstants.PROCESSING_PAGE;
    }
}