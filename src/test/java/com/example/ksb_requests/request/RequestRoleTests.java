package com.example.ksb_requests.request;

import com.example.ksb_requests.auth.SessionUser;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class RequestRoleTests {
    private final ObjectMapper mapper = new ObjectMapper();
    private final RequestService isolated = new RequestService(null, null);
    private SessionUser user(String role) { return new SessionUser(5, "test", "Test", "IT", role); }

    @Test void analystCannotCreateEitherKindOrEditEvenOwnRequest() {
        for (String role : new String[]{"analyst", "unknown", ""}) {
            var actor = user(role);
            assertForbidden(() -> isolated.createBug(null, actor));
            assertForbidden(() -> isolated.createProcess(null, actor));
            assertForbidden(() -> isolated.update(1, 1, null, actor, mapper));
        }
    }

    @Test void employeeStillCreatesAndAnalystStillReviews() throws Exception {
        var row = mapper.readValue("{\"id\":1,\"authorId\":5,\"kind\":\"bug\",\"status\":\"new\",\"version\":1}", Request.class);
        var repository = new RequestRepository(null, null) {
            @Override public Integer createBug(Integer author, BugRequest.Create data, String contact) {
                assertEquals(5, author); return 1;
            }
            @Override public Integer createProcess(Integer author, ProcessRequest.Create data, String contact) {
                assertEquals(5, author); return 2;
            }
            @Override public Optional<Request> findById(Integer id) { return Optional.of(row); }
            @Override public int updateBug(Integer id, Integer author, Integer version, BugRequest.Create data, String contact) {return 1;}
            @Override public int review(Integer id, Integer version, String status, String note) {return 1;}
        };
        var service = new RequestService(repository, new AttachmentService(null, repository));
        var bug = mapper.readValue("{\"contactName\":\"Test\"}", BugRequest.Create.class);
        assertEquals(1, service.createBug(bug, user("employee")));
        var edit = mapper.readTree("{\"kind\":\"bug\",\"contactName\":\"Test\"}");
        assertDoesNotThrow(() -> service.update(1, 1, edit, user("employee"), mapper));
        var process = mapper.readValue("{\"contactName\":\"Test\",\"steps\":[{\"who\":\"A\",\"what\":\"B\"}],\"roleTimes\":[{\"role\":\"A\",\"min\":5}]}", ProcessRequest.Create.class);
        assertEquals(2, service.createProcess(process, user("employee")));
        assertDoesNotThrow(() -> service.review(1, new RequestService.Review(1, "work", "Test"), user("analyst")));
        assertForbidden(() -> service.review(1, new RequestService.Review(1, "work", "Test"), user("employee")));
    }

    @Test void employeeCannotEditAnotherAuthorsRequest() throws Exception {
        var row = mapper.readValue("{\"id\":1,\"authorId\":99,\"status\":\"new\",\"version\":1}", Request.class);
        var repository = new RequestRepository(null, null) {
            @Override public Optional<Request> findById(Integer id) {return Optional.of(row);}
        };
        var service = new RequestService(repository, null);
        assertForbidden(() -> service.update(1, 1, null, user("employee"), mapper));
    }
    private void assertForbidden(org.junit.jupiter.api.function.Executable action) {
        var exception = assertThrows(ResponseStatusException.class, action);
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
}
