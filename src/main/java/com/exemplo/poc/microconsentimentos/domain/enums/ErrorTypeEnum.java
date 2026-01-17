package com.exemplo.poc.microconsentimentos.domain.enums;
public enum ErrorTypeEnum {
    INVALID_ACCOUNT_PERMISSION("Permissão inválida"),
    INFRASTRUCTURE_ERROR("Erro de infra"),
    INVALID_DATA("Dados inválidos");
    private String message;
    ErrorTypeEnum(String s) { this.message = s; }
    public String getMessage() { return message; }
}