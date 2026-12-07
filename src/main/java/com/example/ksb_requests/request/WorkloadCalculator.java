package com.example.ksb_requests.request;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Расчёт трудозатрат
public final class WorkloadCalculator {

    private WorkloadCalculator() {
    }

    // Оценка по участнику
    public record RoleEstimate(
            String role,
            double hoursPerMonth,
            double sharePercent) {
    }

    // Общая оценка трудозатрат
    public record Estimate(
            double minutesPerOperation,
            double hoursPerMonth,
            double hoursPerYear,
            List<RoleEstimate> roles) {
    }

    // Время участника на операцию и на единицу
    private record RoleMinutes(double fixed, double perUnit) {
    }

    // Минимальная, средняя и максимальная оценки
    public record Result(Estimate min, Estimate middle, Estimate max) {
    }

    // Расчёт трудозатрат заявки
    public static Result calculate(Request request) {
        var roleTimes = request.roleTimes();

        if (request.freqN() == null || request.freqN() <= 0
                || request.freqPeriod() == null
                || roleTimes == null || !roleTimes.isArray() || roleTimes.isEmpty()) {
            return null;
        }

        // Перевод частоты в месяц: 21 рабочий день или 4,33 недели
        double multiplier = switch (request.freqPeriod()) {
            case "day" -> 21;
            case "week" -> 4.33;
            case "month" -> 1;
            case "year" -> 1.0 / 12;
            default -> 0;
        };

        if (multiplier == 0) {
            return null;
        }

        double fixedMinutes = 0;
        double minutesPerUnit = 0;
        boolean hasPerUnit = false;

        Map<String, RoleMinutes> minutesByRole = new LinkedHashMap<>();
        for (var entry : roleTimes) {
            var min = entry.path("min");
            if (!min.isNumber() || !Double.isFinite(min.asDouble()) || min.asDouble() <= 0) {
                return null;
            }
            var roleNode = entry.path("role");
            if (!roleNode.isString() || roleNode.stringValue().isBlank()) {
                return null;
            }

            String role = roleNode.stringValue().trim();
            double minutes = min.asDouble();
            RoleMinutes previous = minutesByRole.getOrDefault(role, new RoleMinutes(0, 0));

            var timeType = entry.path("timeType");
            if (timeType.isMissingNode() || "per_operation".equals(timeType.asString(null))) {
                fixedMinutes += minutes;
                minutesByRole.put(role, new RoleMinutes(previous.fixed() + minutes, previous.perUnit()));
            } else if ("per_unit".equals(timeType.asString(null))) {
                minutesPerUnit += minutes;
                minutesByRole.put(role, new RoleMinutes(previous.fixed(), previous.perUnit() + minutes));
                hasPerUnit = true;
            } else {
                return null;
            }
        }

        double operationsPerMonth = request.freqN() * multiplier;

        if (!hasPerUnit) {
            Estimate estimate = estimate(fixedMinutes, operationsPerMonth, minutesByRole, 0);
            return new Result(estimate, estimate, estimate);
        }

        Integer unitsMin = request.unitsMin();
        Integer unitsMax = request.unitsMax();

        if (unitsMin == null || unitsMax == null || unitsMin < 1 || unitsMax < unitsMin) {
            return null;
        }

        // Середина диапазона — оценка, а не измеренное среднее
        double middleUnits = (unitsMin.doubleValue() + unitsMax) / 2;

        return new Result(
                estimate(fixedMinutes + minutesPerUnit * unitsMin,
                        operationsPerMonth, minutesByRole, unitsMin),
                estimate(fixedMinutes + minutesPerUnit * middleUnits,
                        operationsPerMonth, minutesByRole, middleUnits),
                estimate(fixedMinutes + minutesPerUnit * unitsMax,
                        operationsPerMonth, minutesByRole, unitsMax));
    }

    // Расчёт часов и долей участников
    private static Estimate estimate(
            double minutes,
            double operationsPerMonth,
            Map<String, RoleMinutes> minutesByRole,
            double units) {

        double hoursPerMonth = operationsPerMonth * minutes / 60;

        List<RoleEstimate> roles = minutesByRole.entrySet().stream()
                .map(entry -> {
                    RoleMinutes time = entry.getValue();
                    double roleMinutes = time.fixed() + time.perUnit() * units;
                    double roleHours = roleMinutes * operationsPerMonth / 60;
                    double share = minutes == 0 ? 0 : roleMinutes / minutes * 100;
                    return new RoleEstimate(entry.getKey(), roleHours, share);
                })
                .toList();

        return new Estimate(minutes, hoursPerMonth, hoursPerMonth * 12, roles);
    }
}
