package com.exemplo.poc.microconsentimentos.view.utils;

import com.exemplo.poc.microconsentimentos.domain.dtos.RecursiveData;
import com.exemplo.poc.openfinancetools.client.contracts.dtos.consent.consentpayment.*;
import com.exemplo.poc.openfinancetools.client.contracts.enums.DayOfWeekEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Slf4j
public class ModelTools {

    private static final String FIRST_PAYMENT_DATE = ".firstPaymentDate";
    private static final String LAST_PAYMENT_DATE = ".lastPaymentDate";
    private static final String QUANTITY = ".quantity";
    private static final String PERIODICITY = ".periodicity";
    private static final String VALUE_PERIODICITY_DIARIO = "Diário";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ModelTools() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void addAttributesToModel(Object object,
                                            Model model,
                                            String prefix) throws IllegalAccessException {
        if (object == null) return;

        if (object instanceof List<?> list) {
            for (int i = 0; i < list.size(); i++) {
                addAttributesToModel(list.get(i), model, prefix + "[" + i + "]");
            }
            return;
        }

        Field[] fields = object.getClass()
                .getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            Object attributeValue = field.get(object);
            if (attributeValue == null) continue;

            String attributeName = field.getName();
            String fullAttributeName = prefix.isEmpty() ? attributeName : prefix + "." + attributeName;
            String finalAttributeName = fullAttributeName.substring(fullAttributeName.lastIndexOf(".") + 1);
            String uniqueAttributeName = model.asMap()
                    .containsKey(finalAttributeName) ? fullAttributeName : finalAttributeName;

            if (attributeValue instanceof String value && isDateField(attributeName)) {
                attributeValue = formatDateAttribute(attributeName, value);
            }

            if (attributeValue instanceof BigDecimal value && isAmountField(attributeName)) {
                attributeValue = formatAmountAttribute(value);
            }

            if (attributeValue instanceof ScheduleDto scheduleDto) {
                processSchedule(scheduleDto, model, fullAttributeName);
                continue;
            }

            if (field.isAnnotationPresent(RecursiveData.class)) {
                addAttributesToModel(attributeValue, model, fullAttributeName);
            }

            model.addAttribute(uniqueAttributeName, attributeValue);
        }
    }

    private static void processSchedule(ScheduleDto scheduleDto,
                                        Model model,
                                        String prefix) {
        if (scheduleDto.getSingle() != null && scheduleDto.getSingle()
                .getDate() != null) {
            String paymentDate = LocalDate.parse(scheduleDto.getSingle()
                            .getDate())
                    .format(DATE_FORMATTER);
            model.addAttribute(prefix + ".paymentDate", paymentDate);
            return;
        }

        if (scheduleDto.getDaily() != null && scheduleDto.getDaily()
                .getStartDate() != null) {
            processDaily(scheduleDto.getDaily(), model, prefix);
            return;
        }

        if (scheduleDto.getWeekly() != null && scheduleDto.getWeekly()
                .getStartDate() != null) {
            processWeekly(scheduleDto.getWeekly(), model, prefix);
            return;
        }

        if (scheduleDto.getMonthly() != null && scheduleDto.getMonthly()
                .getDayOfMonth() != null) {
            processMonthly(scheduleDto.getMonthly(), model, prefix);
            return;
        }

        if (scheduleDto.getCustom() != null && scheduleDto.getCustom()
                .getDates() != null) {
            processCustom(scheduleDto.getCustom(), model, prefix);
        }
    }

    private static void processDaily(DailyDto dailySchedule,
                                     Model model,
                                     String prefix) {
        LocalDate startDate = LocalDate.parse(dailySchedule.getStartDate());
        String firstPaymentDate = startDate.format(DATE_FORMATTER);
        String lastPaymentDate = startDate.plusDays(dailySchedule.getQuantity() - 1L)
                .format(DATE_FORMATTER);

        model.addAttribute(prefix + FIRST_PAYMENT_DATE, firstPaymentDate);
        model.addAttribute(prefix + LAST_PAYMENT_DATE, lastPaymentDate);
        model.addAttribute(prefix + QUANTITY, dailySchedule.getQuantity());
        model.addAttribute(prefix + PERIODICITY, VALUE_PERIODICITY_DIARIO);
    }

    private static void processWeekly(WeeklyDto weeklySchedule,
                                      Model model,
                                      String prefix) {
        LocalDate startDate = LocalDate.parse(weeklySchedule.getStartDate());
        DayOfWeek targetDay = mapWeekDay(weeklySchedule.getDayOfWeek());

        LocalDate firstPaymentDateDate = startDate.with(TemporalAdjusters.nextOrSame(targetDay));
        String firstPaymentDate = firstPaymentDateDate.format(DATE_FORMATTER);

        int paymentCount = weeklySchedule.getQuantity().intValue();

        LocalDate finalPaymentDate = (paymentCount == 1)
                ? firstPaymentDateDate
                : firstPaymentDateDate.plusWeeks(paymentCount - 1L);
        String lastPaymentDate = finalPaymentDate.format(DATE_FORMATTER);

        String dayOfWeekFormatted = weeklySchedule.getDayOfWeek()
                .toString()
                .toLowerCase()
                .replace("_", "-");
        String dayOfWeekPluralForm = dayOfWeekFormatted.contains("-")
                ? Arrays.stream(dayOfWeekFormatted.split("-"))
                .map(part -> part + "s")
                .collect(Collectors.joining("-"))
                : dayOfWeekFormatted + "s";
        String dayOfWeekPreposition = dayOfWeekPluralForm.endsWith("as") ? "nas" : "nos";
        String weeklyPeriodicityMessage = "Semanalmente, " + dayOfWeekPreposition + " " + dayOfWeekPluralForm;

        model.addAttribute(prefix + FIRST_PAYMENT_DATE, firstPaymentDate);
        model.addAttribute(prefix + LAST_PAYMENT_DATE, lastPaymentDate);
        model.addAttribute(prefix + PERIODICITY, weeklyPeriodicityMessage);
        model.addAttribute(prefix + QUANTITY, paymentCount);
    }

    private static void processMonthly(MonthlyDto monthlySchedule,
                                       Model model,
                                       String prefix) {
        LocalDate startDate = LocalDate.parse(monthlySchedule.getStartDate());
        String firstPaymentDate = startDate.format(DATE_FORMATTER);

        int targetDayOfMonth = monthlySchedule.getDayOfMonth();
        int quantity = monthlySchedule.getQuantity();
        LocalDate lastBase = startDate.plusMonths(quantity - 1L);
        int maxDay = lastBase.lengthOfMonth();
        LocalDate lastDate = lastBase.withDayOfMonth(Math.min(targetDayOfMonth, maxDay));
        String lastPaymentDate = lastDate.format(DATE_FORMATTER);

        model.addAttribute(prefix + FIRST_PAYMENT_DATE, firstPaymentDate);
        model.addAttribute(prefix + LAST_PAYMENT_DATE, lastPaymentDate);
        model.addAttribute(prefix + QUANTITY, quantity);
        model.addAttribute(prefix + ".monthly.quantity", quantity);

        String periodicity = targetDayOfMonth == 31
                ? "Mensalmente, no último dia de cada mês"
                : "Mensalmente, no dia " + targetDayOfMonth + " de cada mês";
        model.addAttribute(prefix + PERIODICITY, periodicity);
    }

    private static void processCustom(CustomDto customSchedule,
                                      Model model,
                                      String prefix) {
        List<String> paymentDates = customSchedule.getDates()
                .stream()
                .map(date -> LocalDate.parse(date)
                        .format(DATE_FORMATTER))
                .toList();

        model.addAttribute(prefix + ".paymentDates", paymentDates);
        model.addAttribute(prefix + PERIODICITY, customSchedule.getAdditionalInformation());
        model.addAttribute(prefix + QUANTITY, paymentDates.size());
    }

    public static DayOfWeek mapWeekDay(DayOfWeekEnum day) {
        return switch (day) {
            case SEGUNDA_FEIRA -> DayOfWeek.MONDAY;
            case TERCA_FEIRA -> DayOfWeek.TUESDAY;
            case QUARTA_FEIRA -> DayOfWeek.WEDNESDAY;
            case QUINTA_FEIRA -> DayOfWeek.THURSDAY;
            case SEXTA_FEIRA -> DayOfWeek.FRIDAY;
            case SABADO -> DayOfWeek.SATURDAY;
            case DOMINGO -> DayOfWeek.SUNDAY;
        };
    }

    private static boolean isDateField(String attributeName) {
        String attributeNameLower = attributeName.toLowerCase();
        return attributeNameLower.endsWith("datetime") || attributeName.equalsIgnoreCase("date");
    }

    private static String formatDateAttribute(String attributeName,
                                              String value) {
        try {
            LocalDateTime ldt = LocalDateTime.parse(value);
            return ldt.toLocalDate()
                    .format(DATE_FORMATTER);
        } catch (DateTimeParseException ex1) {
            try {
                String newDate = value;
                if (newDate.length() == 10) {
                    newDate += "T23:59:59";
                }
                OffsetDateTime odt = OffsetDateTime.parse(newDate, DateTimeFormatter.ISO_DATE_TIME);
                return odt.toLocalDate()
                        .format(DATE_FORMATTER);
            } catch (DateTimeParseException ex2) {
                log.warn("ModelTools: não conseguiu parsear '{}'='{}' como data", attributeName, value);
                return value;
            }
        }
    }

    private static boolean isAmountField(String attributeName) {
        return attributeName.toLowerCase()
                .contains("amount");
    }

    private static String formatAmountAttribute(BigDecimal amount) {
        NumberFormat fmt = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
        return fmt.format(amount);
    }
}