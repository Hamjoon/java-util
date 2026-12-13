package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toDuration_31_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the implementation of toDuration does not need it for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1. Converting an ISO‑8601 duration string supplied inside a Map
        // -----------------------------------------------------------------
        Map<String, Object> isoMap = new HashMap<>();
        isoMap.put("value", "PT1H30M15.5S"); // 1 hour, 30 minutes, 15.5 seconds

        Duration expectedIso = Duration.ofHours(1)
                                        .plusMinutes(30)
                                        .plusSeconds(15)
                                        .plusMillis(500);
        Duration actualIso = MapConversions.toDuration(isoMap, mockConverter);
        assertThat(actualIso, is(expectedIso));

        // -----------------------------------------------------------------
        // 2. Converting a simple numeric value (milliseconds) supplied inside a Map
        // -----------------------------------------------------------------
        Map<String, Object> millisMap = new HashMap<>();
        millisMap.put("value", 12_345L); // 12.345 seconds

        Duration expectedMillis = Duration.ofMillis(12_345L);
        Duration actualMillis = MapConversions.toDuration(millisMap, mockConverter);
        assertThat(actualMillis, is(expectedMillis));

        // -----------------------------------------------------------------
        // 3. Passing an already‑converted Duration inside a Map should return the same instance
        // -----------------------------------------------------------------
        Duration already = Duration.ofDays(2);
        Map<String, Object> durationMap = new HashMap<>();
        durationMap.put("value", already);

        Duration result = MapConversions.toDuration(durationMap, mockConverter);
        assertSame("When a Duration is supplied it should be returned unchanged", already, result);

        // -----------------------------------------------------------------
        // 4. Null input should yield null (the method is expected to be null‑safe)
        // -----------------------------------------------------------------
        assertNull("Null input must produce null output", MapConversions.toDuration(null, mockConverter));
    }
}
