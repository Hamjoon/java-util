package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_STest {

    /**
     * Provides a minimal {@link Converter} stub that returns an empty options map.
     * The stub is created with Mockito so we do not need to implement the whole
     * interface.
     */
    private static Converter dummyConverter() {
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(Collections.emptyMap());
        return converter;
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = dummyConverter();

        // 1. Normal conversion from a Double representing epoch seconds (including fractional part)
        Double epochSeconds = 1622548800.123; // 2021‑06‑01T12:00:00.123Z
        LocalDateTime actual = DoubleConversions.toLocalDateTime(epochSeconds, converter);

        long wholeSeconds = epochSeconds.longValue();
        int nanos = (int) Math.round((epochSeconds - wholeSeconds) * 1_000_000_000L);
        LocalDateTime expected = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(wholeSeconds, nanos),
                ZoneId.systemDefault());

        assertEquals("Conversion from Double epoch seconds should match expected LocalDateTime",
                expected, actual);

        // 2. Null input should return null (still using a non‑null converter to avoid NPE)
        assertNull("Null source should produce null",
                DoubleConversions.toLocalDateTime(null, converter));

        // 3. Non‑numeric input should also return null (method is tolerant and does not throw)
        assertNull("Non‑numeric source should produce null",
                DoubleConversions.toLocalDateTime("not a number", converter));
    }
}
