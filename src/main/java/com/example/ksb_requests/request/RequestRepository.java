package com.example.ksb_requests.request;

import java.util.Optional;
import java.time.OffsetDateTime;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Repository
public class RequestRepository {

        private final JdbcTemplate jdbc;
        private final ObjectMapper objectMapper;

        public RequestRepository(
                        JdbcTemplate jdbc,
                        ObjectMapper objectMapper) {
                this.jdbc = jdbc;
                this.objectMapper = objectMapper;
        }

        public Optional<Request> findById(Integer id) {
                String sql = "SELECT * FROM public.get_request_by_id(?)";

                return jdbc.query(sql, (rs, rowNum) -> new Request(
                                rs.getObject("id", Integer.class),
                                rs.getObject("author_id", Integer.class),
                                rs.getString("kind"),
                                rs.getString("kind_module"),
                                rs.getString("title"),
                                rs.getString("status"),
                                rs.getString("analyst_note"),
                                rs.getObject("version", Integer.class),
                                rs.getObject("created_at", OffsetDateTime.class),
                                rs.getObject("updated_at", OffsetDateTime.class),
                                rs.getObject("reviewed_at", OffsetDateTime.class),

                                rs.getString("contact_name"),
                                rs.getString("contact_dept"),
                                rs.getString("contact_phone"),

                                objectMapper.readTree(rs.getString("steps")),
                                objectMapper.readTree(rs.getString("participants")),
                                rs.getString("other_part"),
                                objectMapper.readTree(rs.getString("systems")),
                                rs.getString("other_sys"),

                                rs.getObject("freq_n", Integer.class),
                                rs.getString("freq_period"),
                                objectMapper.readTree(rs.getString("role_times")),
                                rs.getBigDecimal("wait_min"),
                                rs.getString("wait_who"),

                                objectMapper.readTree(rs.getString("problem_types")),
                                rs.getString("problem_example"),
                                rs.getString("documents"),
                                rs.getString("tobe"),
                                rs.getString("rules"),
                                rs.getString("rules_link"),

                                rs.getString("opt_client"),
                                rs.getString("opt_income"),
                                rs.getString("opt_losses"),
                                rs.getString("opt_target"),
                                rs.getString("opt_deadline"),
                                rs.getString("opt_links"),
                                rs.getObject("units_min", Integer.class),
                                rs.getObject("units_max", Integer.class),
                                rs.getString("unit_name"),

                                rs.getString("bug_where"),
                                rs.getString("bug_steps"),
                                rs.getString("bug_expected"),
                                rs.getString("bug_actual"),
                                rs.getObject("bug_when", OffsetDateTime.class),
                                rs.getString("bug_severity"),
                                rs.getString("bug_affected"),
                                rs.getString("bug_links")), id).stream().findFirst();
        }

        public List<Request> findMyRequests(Integer authorId) {
                return jdbc.query("SELECT * FROM public.find_my_requests(?)", this::mapRequest, authorId);
        }

        public List<AnalystRow> findAllForAnalyst() {
                return jdbc.query("""
                                SELECT r.*, u.full_name AS author_name
                                FROM public.requests r JOIN public.users u ON u.id = r.author_id
                                ORDER BY CASE WHEN r.status = 'new' THEN 0 ELSE 1 END,
                                    CASE WHEN r.status = 'new'
                                        THEN COALESCE(r.updated_at, r.created_at)
                                        ELSE r.created_at
                                    END DESC,
                                    r.id DESC
                                """, (rs, row) -> new AnalystRow(mapRequest(rs, row), rs.getString("author_name")));
        }

        public record AnalystRow(Request request, String authorName) {
        }

        private Request mapRequest(java.sql.ResultSet rs, int row) throws java.sql.SQLException {
                return new Request(
                                rs.getObject("id", Integer.class),
                                rs.getObject("author_id", Integer.class),
                                rs.getString("kind"),
                                rs.getString("kind_module"),
                                rs.getString("title"),
                                rs.getString("status"),
                                rs.getString("analyst_note"),
                                rs.getObject("version", Integer.class),
                                rs.getObject("created_at", OffsetDateTime.class),
                                rs.getObject("updated_at", OffsetDateTime.class),
                                rs.getObject("reviewed_at", OffsetDateTime.class),

                                rs.getString("contact_name"),
                                rs.getString("contact_dept"),
                                rs.getString("contact_phone"),

                                objectMapper.readTree(rs.getString("steps")),
                                objectMapper.readTree(rs.getString("participants")),
                                rs.getString("other_part"),
                                objectMapper.readTree(rs.getString("systems")),
                                rs.getString("other_sys"),

                                rs.getObject("freq_n", Integer.class),
                                rs.getString("freq_period"),
                                objectMapper.readTree(rs.getString("role_times")),
                                rs.getBigDecimal("wait_min"),
                                rs.getString("wait_who"),

                                objectMapper.readTree(rs.getString("problem_types")),
                                rs.getString("problem_example"),
                                rs.getString("documents"),
                                rs.getString("tobe"),
                                rs.getString("rules"),
                                rs.getString("rules_link"),

                                rs.getString("opt_client"),
                                rs.getString("opt_income"),
                                rs.getString("opt_losses"),
                                rs.getString("opt_target"),
                                rs.getString("opt_deadline"),
                                rs.getString("opt_links"),
                                rs.getObject("units_min", Integer.class),
                                rs.getObject("units_max", Integer.class),
                                rs.getString("unit_name"),

                                rs.getString("bug_where"),
                                rs.getString("bug_steps"),
                                rs.getString("bug_expected"),
                                rs.getString("bug_actual"),
                                rs.getObject("bug_when", OffsetDateTime.class),
                                rs.getString("bug_severity"),
                                rs.getString("bug_affected"),
                                rs.getString("bug_links"));
        }

        public int review(Integer id, Integer version, String status, String note) {
                return jdbc.update("""
                                UPDATE public.requests
                                SET status = ?, analyst_note = ?, reviewed_at = now(), version = version + 1
                                WHERE id = ? AND version = ?
                                """, status, note, id, version);
        }

        public int updateBug(Integer id, Integer authorId, Integer version, BugRequest.Create data, String contactName) {
                return jdbc.update("""
                                UPDATE public.requests
                                SET kind_module = ?,
                                    title = ?,
                                    contact_name = ?,
                                    contact_dept = ?,
                                    contact_phone = ?,
                                    bug_where = ?,
                                    bug_steps = ?,
                                    bug_expected = ?,
                                    bug_actual = ?,
                                    bug_when = ?,
                                    bug_severity = ?,
                                    bug_affected = ?,
                                    bug_links = ?,
                                    status = 'new', updated_at = now(), version = version + 1
                                WHERE id = ? AND author_id = ? AND version = ?
                                  AND status IN ('new', 'clarify')
                                """,
                                data.kindModule(),
                                data.title(),
                                contactName,
                                data.contactDept(),
                                data.contactPhone(),
                                data.bugWhere(),
                                data.bugSteps(),
                                data.bugExpected(),
                                data.bugActual(),
                                data.bugWhen(),
                                data.bugSeverity(),
                                data.bugAffected(),
                                data.bugLinks(),
                                id, authorId, version);
        }

        public int updateProcess(Integer id, Integer authorId, Integer version, ProcessRequest.Create data, String contactName) {
                return jdbc.update("""
                                UPDATE public.requests
                                SET kind_module = ?,
                                    title = ?,
                                    contact_name = ?,
                                    contact_dept = ?,
                                    contact_phone = ?,
                                    steps = CAST(? AS jsonb),
                                    participants = CAST(? AS jsonb),
                                    other_part = ?,
                                    systems = CAST(? AS jsonb),
                                    other_sys = ?,
                                    freq_n = ?,
                                    freq_period = ?,
                                    role_times = CAST(? AS jsonb),
                                    wait_min = ?,
                                    wait_who = ?,
                                    problem_types = CAST(? AS jsonb),
                                    problem_example = ?,
                                    documents = ?,
                                    tobe = ?,
                                    rules = ?,
                                    rules_link = ?,
                                    opt_client = ?,
                                    opt_income = ?,
                                    opt_losses = ?,
                                    opt_target = ?,
                                    opt_deadline = ?,
                                    opt_links = ?,
                                    units_min = ?,
                                    units_max = ?,
                                    unit_name = ?,
                                    status = 'new', updated_at = now(), version = version + 1
                                WHERE id = ? AND author_id = ? AND version = ?
                                  AND status IN ('new', 'clarify')
                                """,
                                data.kindModule(),
                                data.title(),
                                contactName,
                                data.contactDept(),
                                data.contactPhone(),
                                data.steps() == null ? null : data.steps().toString(),
                                data.participants() == null ? null : data.participants().toString(),
                                data.otherPart(),
                                data.systems() == null ? null : data.systems().toString(),
                                data.otherSys(),
                                data.freqN(),
                                data.freqPeriod(),
                                data.roleTimes() == null ? null : data.roleTimes().toString(),
                                data.waitMin(),
                                data.waitWho(),
                                data.problemTypes() == null ? null : data.problemTypes().toString(),
                                data.problemExample(),
                                data.documents(),
                                data.tobe(),
                                data.rules(),
                                data.rulesLink(),
                                data.optClient(),
                                data.optIncome(),
                                data.optLosses(),
                                data.optTarget(),
                                data.optDeadline(),
                                data.optLinks(),
                                data.unitsMin(),
                                data.unitsMax(),
                                data.unitName(),
                                id, authorId, version);
        }

        public Integer createBug(Integer authorId, BugRequest.Create data, String contactName) {
                String sql = """
                                SELECT public.create_bug_request(
                                ?, ?, ?, ?, ?, ?, ?,
                                ?, ?, ?, ?, ?, ?, ?
                                )
                                """;

                return jdbc.queryForObject(
                                sql,
                                Integer.class,
                                authorId,
                                data.kindModule(),
                                data.title(),
                                contactName,
                                data.contactDept(),
                                data.contactPhone(),
                                data.bugWhere(),
                                data.bugSteps(),
                                data.bugExpected(),
                                data.bugActual(),
                                data.bugWhen(),
                                data.bugSeverity(),
                                data.bugAffected(),
                                data.bugLinks());
        }

        public Integer createProcess(
                        Integer authorId,
                        ProcessRequest.Create data, String contactName) {

                String sql = """
                                SELECT public.create_process_request(
                                    ?, ?, ?, ?,
                                    ?, ?, ?,
                                    CAST(? AS jsonb),
                                    CAST(? AS jsonb),
                                    ?,
                                    CAST(? AS jsonb),
                                    ?,
                                    ?, ?,
                                    CAST(? AS jsonb),
                                    ?, ?,
                                    CAST(? AS jsonb),
                                        ?, ?, ?, ?, ?,
                                        ?, ?, ?, ?, ?, ?,
                                        ?, ?, ?
                                        )
                                """;

                return jdbc.queryForObject(
                                sql,
                                Integer.class,
                                authorId,
                                data.kind(),
                                data.kindModule(),
                                data.title(),
                                contactName,
                                data.contactDept(),
                                data.contactPhone(),

                                data.steps() == null ? null : data.steps().toString(),
                                data.participants() == null ? null : data.participants().toString(),
                                data.otherPart(),
                                data.systems() == null ? null : data.systems().toString(),
                                data.otherSys(),

                                data.freqN(),
                                data.freqPeriod(),
                                data.roleTimes() == null ? null : data.roleTimes().toString(),
                                data.waitMin(),
                                data.waitWho(),

                                data.problemTypes() == null ? null : data.problemTypes().toString(),
                                data.problemExample(),
                                data.documents(),
                                data.tobe(),
                                data.rules(),
                                data.rulesLink(),

                                data.optClient(),
                                data.optIncome(),
                                data.optLosses(),
                                data.optTarget(),
                                data.optDeadline(),
                                data.optLinks(),
                                data.unitsMin(),
                                data.unitsMax(),
                                data.unitName());

        }
}
