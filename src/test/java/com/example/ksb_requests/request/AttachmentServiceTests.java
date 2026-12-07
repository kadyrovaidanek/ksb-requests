package com.example.ksb_requests.request;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AttachmentServiceTests {
    private final AttachmentService service = new AttachmentService(null, null);
    @Test void acceptsPngBasedOnContentAndSanitizesName() throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", bytes);
        var files = service.prepare(List.of(new AttachmentService.Input(null, "../screen\n.png", Base64.getEncoder().encodeToString(bytes.toByteArray()))));
        assertEquals("image/png", files.getFirst().contentType());
        assertFalse(files.getFirst().name().contains("/"));
        assertFalse(files.getFirst().name().contains("\n"));
    }
    @Test void acceptsScreenshotLargerThanOneMegabyte() throws Exception {
        var image = new BufferedImage(800, 800, BufferedImage.TYPE_INT_RGB);
        var random = new Random(1);
        for (int y = 0; y < 800; y++) for (int x = 0; x < 800; x++) image.setRGB(x, y, random.nextInt());
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        assertTrue(bytes.size() > 1048576);
        var input = new AttachmentService.Input(null, "screenshot.png", Base64.getEncoder().encodeToString(bytes.toByteArray()));
        assertEquals(bytes.size(), service.prepare(List.of(input)).getFirst().content().length);
    }
    @Test void rejectsTextDisguisedAsImage() {
        var input = new AttachmentService.Input(null, "image.png", Base64.getEncoder().encodeToString("not an image".getBytes()));
        assertThrows(ResponseStatusException.class, () -> service.prepare(List.of(input)));
    }
    @Test void rejectsOversizedAndTooManyImages() {
        var oversized = new AttachmentService.Input(null, "big.png", "A".repeat(2796205));
        assertThrows(ResponseStatusException.class, () -> service.prepare(List.of(oversized)));
        var existing = new AttachmentService.Input(1L, null, null);
        assertThrows(ResponseStatusException.class, () -> service.prepare(Collections.nCopies(4, existing)));
    }
    @Test void rejectsDuplicateIdsAndPreservesAbsentListForOlderClients() {
        var existing = new AttachmentService.Input(1L, null, null);
        assertThrows(ResponseStatusException.class, () -> service.prepare(List.of(existing, existing)));
        assertNull(service.prepare(null));
        assertTrue(service.prepare(List.of()).isEmpty());
    }
}
