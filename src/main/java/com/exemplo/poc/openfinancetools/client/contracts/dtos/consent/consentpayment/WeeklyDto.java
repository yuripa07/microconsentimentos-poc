package com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.consentpayment;
import lombok.Data;
import com.exemplo.poc.openfinancetools.client.contracts.enums.DayOfWeekEnum;
@Data public class WeeklyDto { private String startDate; private Long quantity; private DayOfWeekEnum dayOfWeek; }
