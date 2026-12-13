package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toDuration_31_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the implementation of toDuration does not need it for the cases we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Converting an ISO‑8601 duration string
        Object isoString = "PT1H30M15.5S"; // 1 hour, 30 minutes, 15.5 seconds
        Duration expectedIso = Duration.ofHours(1)
                                        .plusMinutes(30)
                                        .plusSeconds(15)
                                        .plusMillis(500);
        Duration actualIso = MapConversions.toDuration(isoString, mockConverter);
        assertThat(actualIso, is(expectedIso));

        // 2. Converting a simple numeric value interpreted as milliseconds
        Object millisNumber = 12345L; // 12.345 seconds
        Duration expectedMillis = Duration.ofMillis(12345L);
        Duration actualMillis = MapConversions.toDuration(millisNumber, mockConverter);
        assertThat(actualMillis, is(expectedMillis));

        // 3. Passing an already‑converted Duration should return the same instance
        Duration already = Duration.ofDays(2);
        Duration result = MapConversions.toDuration(already, mockConverter);
        assertSame("When a Duration is supplied it should be returned unchanged", already, result);

        // 4. Null input should yield null (the method is expected to be null‑safe)
        assertNull("Null input must produce null output", MapConversions.toDuration(null, mockConverter));
    }
}
