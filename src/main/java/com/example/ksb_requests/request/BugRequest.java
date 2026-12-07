package com.example.ksb_requests.request;

import java.time.OffsetDateTime;

// Данные заявки о баге
public final class BugRequest {

        private BugRequest() {
        }

        public record Create(
                        String kindModule,
                        String title,
                        String contactName,
                        String contactDept,
                        String contactPhone,
                        String bugWhere,
                        String bugSteps,
                        String bugExpected,
                        String bugActual,
                        OffsetDateTime bugWhen,
                        String bugSeverity,
                        String bugAffected,
                        String bugLinks,
                        java.util.List<AttachmentService.Input> attachments) {
        }

        public record Response(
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
                        String bugWhere,
                        String bugSteps,
                        String bugExpected,
                        String bugActual,
                        OffsetDateTime bugWhen,
                        String bugSeverity,
                        String bugAffected,
                        String bugLinks) {
                public static Response from(Request request) {
                        return new Response(
                                        request.id(),
                                        request.authorId(),
                                        request.kind(),
                                        request.kindModule(),
                                        request.title(),
                                        request.status(),
                                        request.analystNote(),
                                        request.version(),
                                        request.createdAt(),
                                        request.updatedAt(),
                                        request.reviewedAt(),
                                        request.contactName(),
                                        request.contactDept(),
                                        request.contactPhone(),
                                        request.bugWhere(),
                                        request.bugSteps(),
                                        request.bugExpected(),
                                        request.bugActual(),
                                        request.bugWhen(),
                                        request.bugSeverity(),
                                        request.bugAffected(),
                                        request.bugLinks());
                }
        }
}