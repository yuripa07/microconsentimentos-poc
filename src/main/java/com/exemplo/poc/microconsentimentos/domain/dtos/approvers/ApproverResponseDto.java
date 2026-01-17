package com.exemplo.poc.microconsentimentos.domain.dtos.approvers;
import lombok.Data;
import java.util.List;
@Data
public class ApproverResponseDto {
    private Boolean showSelectors;
    private List<ApproverNameDto> availableApprovers;
    public String toJson() { return "{}"; }
}
