package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import java.time.Instant;
import java.sql.Timestamp;
import org.mockito.Mockito;

public class DurationConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // ----- happy path: valid Duration -----
        Duration duration = Duration.ofSeconds(5, 123_000_000); // 5 seconds + 123 ms
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));

        // Converter is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp actual = DurationConversions.toTimestamp(duration, mockConverter);

        assertEquals("Timestamp should represent epoch plus the given duration", expected, actual);

        // ----- error path: object not a Duration -----
        try {
            DurationConversions.toTimestamp("not a duration", mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
