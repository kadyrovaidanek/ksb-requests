package com.example.ksb_requests.request;

import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Request(
                Integer id,
                Integer authorId,
                String kind,
                String kindModule,
                String title,
                String status,
                String analystNote,
                Integer version,
                OffsetDateTime createdAt,
                OffsetDateTime updatedAt,
                OffsetDateTime reviewedAt,

                String contactName,
                String contactDept,
                String contactPhone,

                JsonNode steps,
                JsonNode participants,
                String otherPart,
                JsonNode systems,
                String otherSys,

                Integer freqN,
                String freqPeriod,
                JsonNode roleTimes,
                BigDecimal waitMin,
                String waitWho,

                JsonNode problemTypes,
                String problemExample,
                String documents,
                String tobe,
                String rules,
                String rulesLink,

                String optClient,
                String optIncome,
                String optLosses,
                String optTarget,
                String optDeadline,
                String optLinks,
                Integer unitsMin,
                Integer unitsMax,
                String unitName,

                String bugWhere,
                String bugSteps,
                String bugExpected,
                String bugActual,
                OffsetDateTime bugWhen,
                String bugSeverity,
                String bugAffected,
                String bugLinks) {
}