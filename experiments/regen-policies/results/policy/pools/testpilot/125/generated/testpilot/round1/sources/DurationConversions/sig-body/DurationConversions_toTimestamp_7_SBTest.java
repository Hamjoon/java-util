package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;

import static org.junit.Assert.*;

public class DurationConversions_toTimestamp_7_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a valid Duration
        Duration duration = Duration.ofSeconds(5).plusMillis(123);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Duration to a Timestamp
        Timestamp actual = DurationConversions.toTimestamp(duration, mockConverter);

        // Assert – the conversion result matches the expected Timestamp
        assertEquals("Timestamp should represent the epoch plus the given duration", expected, actual);

        // ---- Negative test: passing an incompatible type should throw ClassCastException ----
        try {
            DurationConversions.toTimestamp("not a Duration", mockConverter);
            fail("Expected ClassCastException when passing a non‑Duration object");
        } catch (ClassCastException expectedException) {
            // Expected path – nothing to do
        }
    }
}
