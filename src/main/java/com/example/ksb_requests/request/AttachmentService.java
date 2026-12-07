package com.example.ksb_requests.request;

import com.example.ksb_requests.auth.SessionUser;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.util.*;

@Service
public class AttachmentService {
    public record Input(Long id, String name, String base64) {}
    public record Info(Long id, String name, String contentType) {}
    public record Prepared(Long id, String name, String contentType, byte[] content) {}
    public record File(String name, String contentType, byte[] content) {}
    private final JdbcTemplate jdbc;
    private final RequestRepository requests;

    public AttachmentService(JdbcTemplate jdbc, RequestRepository requests) {
        this.jdbc = jdbc;
        this.requests = requests;
    }

    public List<Prepared> prepare(List<Input> inputs) {
        if (inputs == null) return null; // Без списка вложений сохраняем прежние файлы.
        if (inputs.size() > 3) throw invalid("Можно прикрепить не более трёх изображений.");
        List<Prepared> result = new ArrayList<>();
        Set<Long> ids = new HashSet<>();
        for (Input input : inputs) {
            if (input == null) throw invalid("Не удалось прочитать вложение.");
            if (input.id() != null) {
                if (!ids.add(input.id()) || input.base64() != null) throw invalid("Некорректное вложение.");
                result.add(new Prepared(input.id(), null, null, null));
                continue;
            }
            String encoded = input.base64();
            if (encoded == null || encoded.length() > 2796204) throw invalid("Изображение должно быть не больше 2 МБ.");
            byte[] bytes;
            try { bytes = Base64.getDecoder().decode(encoded); }
            catch (IllegalArgumentException exception) { throw invalid("Не удалось прочитать изображение."); }
            if (bytes.length == 0 || bytes.length > 2097152) throw invalid("Изображение должно быть не больше 2 МБ.");
            String type;
            // Проверяем содержимое изображения, а не расширение имени
            try (var stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                var readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) throw invalid("Допустимы только изображения PNG и JPEG.");
                var reader = readers.next();
                try {
                    reader.setInput(stream);
                    String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                    type = switch (format) {
                        case "png" -> "image/png";
                        case "jpeg", "jpg" -> "image/jpeg";
                        default -> throw invalid("Допустимы только изображения PNG и JPEG.");
                    };
                    long pixels = (long) reader.getWidth(0) * reader.getHeight(0);
                    if (pixels > 10000000) throw invalid("Разрешение изображения слишком большое: максимум 10 мегапикселей.");
                    if (reader.read(0) == null) throw invalid("Изображение повреждено.");
                } finally { reader.dispose(); }
            } catch (java.io.IOException exception) { throw invalid("Изображение повреждено."); }
            String name = input.name() == null ? "Изображение" : input.name().replaceAll("[\\p{Cntrl}/\\\\]", "_");
            if (name.length() > 200) name = name.substring(0, 200);
            result.add(new Prepared(null, name, type, bytes));
        }
        return result;
    }

    public void save(Integer requestId, List<Prepared> files) {
        if (files == null) return;
        Set<Long> retained = new HashSet<>();
        for (Prepared file : files) {
            if (file.id() == null) continue;
            // Нельзя привязать чужое вложение по его ID
            boolean belongs = Boolean.TRUE.equals(jdbc.queryForObject(
                    "SELECT EXISTS(SELECT 1 FROM public.request_attachments WHERE id = ? AND request_id = ?)",
                    Boolean.class, file.id(), requestId));
            if (!belongs) throw invalid("Вложение не принадлежит этой заявке.");
            retained.add(file.id());
        }
        for (Info old : listUnchecked(requestId)) {
            if (!retained.contains(old.id())) jdbc.update("DELETE FROM public.request_attachments WHERE id = ? AND request_id = ?", old.id(), requestId);
        }
        for (Prepared file : files) {
            if (file.id() == null) jdbc.update("INSERT INTO public.request_attachments(request_id, file_name, content_type, content) VALUES (?, ?, ?, ?)",
                    requestId, file.name(), file.contentType(), file.content());
        }
    }

    private List<Info> listUnchecked(Integer requestId) {
        return jdbc.query("SELECT id, file_name, content_type FROM public.request_attachments WHERE request_id = ? ORDER BY id",
                (rs, row) -> new Info(rs.getLong("id"), rs.getString("file_name"), rs.getString("content_type")), requestId);
    }

    // Изображения доступны автору заявки и аналитику
    private void requireAccess(Integer requestId, SessionUser user) {
        var request = requests.findById(requestId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"analyst".equals(user.role()) && !request.authorId().equals(user.id()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    public List<Info> list(Integer requestId, SessionUser user) {
        requireAccess(requestId, user);
        return listUnchecked(requestId);
    }

    public File get(Integer requestId, Long attachmentId, SessionUser user) {
        requireAccess(requestId, user);
        return jdbc.query("SELECT file_name, content_type, content FROM public.request_attachments WHERE request_id = ? AND id = ?",
                (rs, row) -> new File(rs.getString("file_name"), rs.getString("content_type"), rs.getBytes("content")), requestId, attachmentId)
                .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ResponseStatusException invalid(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
