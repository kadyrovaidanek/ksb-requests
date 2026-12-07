package com.example.ksb_requests.request;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;

class ProcessValidationTests {
    private final ObjectMapper mapper = new ObjectMapper();
    private final RequestService service = new RequestService(null, null);
    private ProcessRequest.Create data(String roleTimes, String range) throws Exception {
        return mapper.readValue("{\"steps\":[{\"who\":\"Специалист\",\"what\":\"Проверяет\"}],\"roleTimes\":" + roleTimes + range + "}", ProcessRequest.Create.class);
    }
    @Test void rejectsZeroNegativeAndNonNumericMinutes() throws Exception {
        for (String minutes : new String[]{"0", "-1", "null", "\"5\""}) {
            var input = data("[{\"role\":\"Специалист\",\"min\":" + minutes + "}]", "");
            var exception = assertThrows(ResponseStatusException.class, () -> service.validateProcess(input));
            assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        }
    }
    @Test void acceptsPositiveFractionAndLegacyFixedTimeWithoutRange() throws Exception {
        var input = data("[{\"role\":\"Специалист\",\"min\":0.5}]", "");
        assertDoesNotThrow(() -> service.validateProcess(input));
    }
    @Test void rejectsMissingReversedAndNonPositiveUnitRangesAndBlankName() throws Exception {
        for (String range : new String[]{"", ",\"unitsMin\":1,\"unitName\":\"платёж\"",
                ",\"unitsMin\":5,\"unitsMax\":2,\"unitName\":\"платёж\"",
                ",\"unitsMin\":0,\"unitsMax\":2,\"unitName\":\"платёж\"",
                ",\"unitsMin\":1,\"unitsMax\":2,\"unitName\":\" \""}) {
            var input = data("[{\"role\":\"Специалист\",\"min\":5,\"timeType\":\"per_unit\"}]", range);
            assertThrows(ResponseStatusException.class, () -> service.validateProcess(input));
        }
    }
    @Test void acceptsMixedTimesAndConstantQuantity() throws Exception {
        var input = data("[{\"role\":\"Специалист\",\"min\":10,\"timeType\":\"per_operation\"},{\"role\":\"Специалист\",\"min\":5,\"timeType\":\"per_unit\"}]",
                ",\"unitsMin\":2,\"unitsMax\":2,\"unitName\":\"платёж\"");
        assertDoesNotThrow(() -> service.validateProcess(input));
    }
    @Test void rejectsUnknownTimeType() throws Exception {
        var input = data("[{\"role\":\"Специалист\",\"min\":5,\"timeType\":\"unknown\"}]", "");
        assertThrows(ResponseStatusException.class, () -> service.validateProcess(input));
    }
    @Test void calculatorRejectsZeroAndComputesRangeCorrectly() throws Exception {
        var zero = mapper.readValue("{\"freqN\":1,\"freqPeriod\":\"day\",\"roleTimes\":[{\"role\":\"A\",\"min\":0}]}", Request.class);
        assertNull(WorkloadCalculator.calculate(zero));
        var input = mapper.readValue("{\"freqN\":1,\"freqPeriod\":\"day\",\"unitsMin\":10,\"unitsMax\":50,\"roleTimes\":[{\"role\":\"A\",\"min\":20},{\"role\":\"A\",\"min\":5,\"timeType\":\"per_unit\"}]}", Request.class);
        var result = WorkloadCalculator.calculate(input);
        assertEquals(70, result.min().minutesPerOperation(), 0.000001);
        assertEquals(170, result.middle().minutesPerOperation(), 0.000001);
        assertEquals(270, result.max().minutesPerOperation(), 0.000001);
        assertEquals(59.5, result.middle().hoursPerMonth(), 0.000001);
    }
}
