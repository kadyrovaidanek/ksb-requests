package com.example.ksb_requests.request;

import com.example.ksb_requests.auth.SessionService;
import com.example.ksb_requests.auth.SessionUser;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/requests/{requestId}/attachments")
public class AttachmentController {
    private final AttachmentService attachments;
    private final SessionService sessions;
    public AttachmentController(AttachmentService attachments, SessionService sessions) {
        this.attachments = attachments;
        this.sessions = sessions;
    }
    private SessionUser user(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return sessions.requireUser(authorization.substring(7));
    }
    @GetMapping
    public List<AttachmentService.Info> list(@PathVariable Integer requestId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return attachments.list(requestId, user(authorization));
    }
    @GetMapping("/{attachmentId}")
    public ResponseEntity<byte[]> file(@PathVariable Integer requestId, @PathVariable Long attachmentId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        var file = attachments.get(requestId, attachmentId, user(authorization));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.contentType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff")
                .body(file.content());
    }
}
