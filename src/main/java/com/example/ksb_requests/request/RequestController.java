package com.example.ksb_requests.request;

import com.example.ksb_requests.auth.AuthController;
import com.example.ksb_requests.auth.SessionService;
import com.example.ksb_requests.auth.SessionUser;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@RestController
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;
    private final SessionService sessionService;
    private final ObjectMapper objectMapper;

    public RequestController(
            RequestService requestService,
            SessionService sessionService, AuthController authController, ObjectMapper objectMapper) {
        this.requestService = requestService;
        this.sessionService = sessionService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/analyst")
    public List<RequestService.AnalystSummary> getAllForAnalyst(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Необходимо передать токен");
        }
        return requestService.getAllForAnalyst(sessionService.requireUser(authorization.substring(7)));
    }

    @GetMapping("/analyst/{id}")
    public Object getAnalystDetail(@PathVariable Integer id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return requestService.getAnalystDetail(id, analystSession(authorization));
    }

    @PutMapping("/analyst/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void review(@PathVariable Integer id, @RequestBody RequestService.Review data,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        requestService.review(id, data, analystSession(authorization));
    }

    private SessionUser analystSession(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Необходимо передать токен");
        }
        return sessionService.requireUser(authorization.substring(7));
    }

    @GetMapping("/{id}")
    public Object getById(
            @PathVariable("id") Integer id,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Необходимо передать токен");
        }

        String token = authorization.substring(7);
        SessionUser user = sessionService.requireUser(token);

        return requestService.getById(id, user);
    }

    @GetMapping
    public List<Object> getMyRequests(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Необходимо передать токен");
        }

        String token = authorization.substring(7);
        SessionUser user = sessionService.requireUser(token);

        return requestService.getMyRequests(user);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(
            @PathVariable("id") Integer id,
            @RequestParam("version") Integer version,
            @RequestBody JsonNode data,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Необходимо передать токен");
        }
        SessionUser user = sessionService.requireUser(authorization.substring(7));
        requestService.update(id, version, data, user, objectMapper);
    }

    @PostMapping("/bug")
    @ResponseStatus(HttpStatus.CREATED)
    public Integer createBug(
            @RequestBody BugRequest.Create data,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Необходимо передать токен");
        }

        String token = authorization.substring(7);
        SessionUser user = sessionService.requireUser(token);

        return requestService.createBug(data, user);
    }

    @PostMapping("/process")
    @ResponseStatus(HttpStatus.CREATED)
    public Integer createProcess(
            @RequestBody ProcessRequest.Create data,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Необходимо передать токен");
        }

        String token = authorization.substring(7);
        SessionUser user = sessionService.requireUser(token);

        return requestService.createProcess(data, user);

    }
    @org.springframework.web.bind.annotation.ExceptionHandler(ResponseStatusException.class)
    public org.springframework.http.ResponseEntity<java.util.Map<String, String>> handleRequestError(
            ResponseStatusException exception) {
        String message = exception.getReason() == null
                ? "Не удалось выполнить запрос" : exception.getReason();
        return org.springframework.http.ResponseEntity.status(exception.getStatusCode())
                .body(java.util.Map.of("message", message));
    }

}
