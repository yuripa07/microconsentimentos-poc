package com.exemplo.poc.microconsentimentos.domain.dtos;
import lombok.Data;
@Data
public class AuthorizationResultDto {
    private boolean success;
    public String toJson() { return "{}"; }
    public boolean isSuccess() { return success; }
}
