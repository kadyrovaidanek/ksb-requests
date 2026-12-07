package com.example.ksb_requests.request;

import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.example.ksb_requests.auth.SessionUser;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RequestService {
    private final RequestRepository repository;

    private final AttachmentService attachments;
    public RequestService(RequestRepository repository, AttachmentService attachments) {
        this.repository = repository;
        this.attachments = attachments;
    }

    public Object getById(Integer id, SessionUser user) {
        Request request = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Заявка не найдена"));

        if (!request.authorId().equals(user.id())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Нет доступа к этой заявке");
        }

        return toResponse(request);

    }

    private String validateContactName(String contactName) {
        if (contactName == null || contactName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Укажите ФИО контактного лица");
        }
        return contactName.trim();
    }

    public List<Object> getMyRequests(SessionUser user) {
        return repository.findMyRequests(user.id())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public record AnalystSummary(Integer id, String title, String kind, String bugSeverity,
            String department, String author, java.time.OffsetDateTime createdAt,
            Double hoursPerMonth, String status, Integer version) {
    }

    public List<AnalystSummary> getAllForAnalyst(SessionUser user) {
        requireAnalyst(user);
        return repository.findAllForAnalyst().stream().map(row -> {
            Request request = row.request();
            var workload = "bug".equals(request.kind()) ? null : WorkloadCalculator.calculate(request);
            return new AnalystSummary(request.id(), request.title(), request.kind(), request.bugSeverity(),
                    request.contactDept(), row.authorName(), request.createdAt(),
                    workload == null ? null : workload.middle().hoursPerMonth(), request.status(), request.version());
        }).toList();
    }

    // Проверяем роль и при прямом обращении к API
    private void requireEmployee(SessionUser user) {
        if (!"employee".equals(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Создавать и изменять заявки может только сотрудник");
        }
    }

    private void requireAnalyst(SessionUser user) {
        if (!"analyst".equals(user.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ только для аналитика");
        }
    }

    public Object getAnalystDetail(Integer id, SessionUser user) {
        requireAnalyst(user);
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка не найдена")));
    }

    public record Review(Integer version, String status, String analystNote) {
    }

    @org.springframework.transaction.annotation.Transactional
    public void review(Integer id, Review data, SessionUser user) {
        requireAnalyst(user);
        if (data.version() == null || data.version() <= 0 || data.status() == null
                || !List.of("new", "clarify", "work", "done", "rejected").contains(data.status())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Некорректный статус или версия");
        }
        String note = data.analystNote() == null ? "" : data.analystNote().strip();
        if ("rejected".equals(data.status()) && note.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите причину отклонения");
        }
        if (repository.review(id, data.version(), data.status(), note) == 0) {
            var status = repository.findById(id).isEmpty() ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            throw new ResponseStatusException(status, "Заявка изменилась или не найдена");
        }
    }

    private Object toResponse(Request request) {
        if ("bug".equals(request.kind())) {
            return BugRequest.Response.from(request);
        }
        return ProcessRequest.Response.from(request);
    }

    @org.springframework.transaction.annotation.Transactional
    public Integer createBug(BugRequest.Create data, SessionUser user) {
        requireEmployee(user);
        var files = attachments.prepare(data.attachments());
        Integer id = repository.createBug(user.id(), data, validateContactName(data.contactName()));
        attachments.save(id, files);
        return id;
    }

    @org.springframework.transaction.annotation.Transactional
    public Integer createProcess(ProcessRequest.Create data, SessionUser user) {
        requireEmployee(user);
        validateProcess(data);
        var files = attachments.prepare(data.attachments());
        Integer id = repository.createProcess(user.id(), data, validateContactName(data.contactName()));
        attachments.save(id, files);
        return id;
    }

    @org.springframework.transaction.annotation.Transactional
    public void update(Integer id, Integer version, JsonNode body, SessionUser user, ObjectMapper mapper) {
        requireEmployee(user);
        Request current = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заявка не найдена"));
        if (!current.authorId().equals(user.id())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к этой заявке");
        }
        // Изменять можно только актуальную версию в разрешённом статусе
        if (!current.version().equals(version)
                || !List.of("new", "clarify").contains(current.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Заявка изменилась или недоступна для редактирования");
        }
        if (!body.isObject() || !current.kind().equals(body.path("kind").asString(null))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Тип заявки нельзя изменить");
        }

        int affected;
        java.util.List<AttachmentService.Prepared> files;
        try {
            if ("bug".equals(current.kind())) {
                // Тип уже проверен; данные бага не содержат поле kind.
                var fields = ((tools.jackson.databind.node.ObjectNode) body).deepCopy();
                fields.remove("kind");
                var data = mapper.treeToValue(fields, BugRequest.Create.class);
                files = attachments.prepare(data.attachments());
                affected = repository.updateBug(id, user.id(), version, data, validateContactName(data.contactName()));
            } else {
                var data = mapper.treeToValue(body, ProcessRequest.Create.class);
                validateProcess(data);
                files = attachments.prepare(data.attachments());
                affected = repository.updateProcess(id, user.id(), version, data, validateContactName(data.contactName()));
            }
        } catch (JacksonException | DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Проверьте данные заявки", exception);
        }
        if (affected == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Заявка изменилась. Откройте её заново");
        }
        attachments.save(id, files);
    }

    // Сервер повторяет проверки формы перед сохранением
    void validateProcess(ProcessRequest.Create data) {
        var steps = data.steps();
        if (steps == null || !steps.isArray() || steps.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "steps должен содержать хотя бы один шаг");
        }

        for (var step : steps) {
            if (!step.isObject()
                    || !step.path("who").isString()
                    || step.path("who").stringValue().isBlank()
                    || !step.path("what").isString()
                    || step.path("what").stringValue().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Каждый отправленный шаг должен содержать who и what");
            }
        }

        var roleTimes = data.roleTimes();
        if (roleTimes == null || !roleTimes.isArray() || roleTimes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "roleTimes должен содержать хотя бы одну запись");
        }

        boolean hasPerUnit = false;
        for (var entry : roleTimes) {
            var min = entry.path("min");
            if (!entry.isObject()
                    || !entry.path("role").isString()
                    || entry.path("role").stringValue().isBlank()
                    || !min.isNumber()
                    || !Double.isFinite(min.asDouble())
                    || min.asDouble() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Укажите участника и минуты больше нуля в каждой строке времени");
            }
            var type = entry.path("timeType");
            if (!type.isMissingNode() && !"per_operation".equals(type.asString(null))
                    && !"per_unit".equals(type.asString(null))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Выберите вид времени: на операцию или на единицу");
            }
            hasPerUnit |= "per_unit".equals(type.asString(null));
        }
        // Диапазон и название нужны только для времени на единицу
        if (hasPerUnit && (data.unitsMin() == null || data.unitsMax() == null
                || data.unitsMin() <= 0 || data.unitsMax() <= 0 || data.unitsMin() > data.unitsMax()
                || data.unitName() == null || data.unitName().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Для времени на единицу укажите название и количество единиц от–до: положительные числа, от не больше до");
        }
    }
}
