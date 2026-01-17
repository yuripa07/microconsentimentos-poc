package com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.consentpayment;
import lombok.Data;
@Data
public class ScheduleDto {
    private SingleDto single;
    private DailyDto daily;
    private WeeklyDto weekly;
    private MonthlyDto monthly;
    private CustomDto custom;
    private String additionalInformation;
}
