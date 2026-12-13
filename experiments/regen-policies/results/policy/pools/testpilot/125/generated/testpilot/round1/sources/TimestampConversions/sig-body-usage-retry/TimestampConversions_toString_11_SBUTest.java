package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that returns an Options object whose
        // ZoneId is UTC.  The concrete type of Options is not important for the
        // test – we only need the getZoneId() method to return the expected
        // ZoneId.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // --------------------------------------------------------------------
        // Helper to compute the expected string using the same pattern logic
        // that the production code uses.  This isolates the test from the
        // implementation while still verifying the observable behaviour.
        // --------------------------------------------------------------------
        Function<Timestamp, String> expectedFormatter = ts -> {
            int nanos = ts.getNanos();
            String pattern;
            if (nanos == 0) {
                pattern = "yyyy-MM-dd'T'HH:mm:ssXXX";
            } else if (nanos % 1_000_000 == 0) {
                pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSXXX";
            } else {
                pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX";
            }
            return ts.toInstant()
                     .atZone(ZoneId.of("UTC"))
                     .format(DateTimeFormatter.ofPattern(pattern));
        };

        // --------------------------------------------------------------------
        // 1. Timestamp with zero nanoseconds (whole seconds)
        // --------------------------------------------------------------------
        Timestamp tsSeconds = Timestamp.valueOf("2023-01-02 12:34:56");
        tsSeconds.setNanos(0); // ensure nanos are zero
        String resultSeconds = TimestampConversions.toString(tsSeconds, mockConverter);
        assertEquals("Whole‑seconds formatting failed",
                     expectedFormatter.apply(tsSeconds), resultSeconds);

        // --------------------------------------------------------------------
        // 2. Timestamp with millisecond precision (nanoseconds divisible by 1_000_000)
        // --------------------------------------------------------------------
        Timestamp tsMillis = Timestamp.valueOf("2023-01-02 12:34:56");
        tsMillis.setNanos(123_000_000); // 123 ms
        String resultMillis = TimestampConversions.toString(tsMillis, mockConverter);
        assertEquals("Millisecond formatting failed",
                     expectedFormatter.apply(tsMillis), resultMillis);

        // --------------------------------------------------------------------
        // 3. Timestamp with full nanosecond precision (not divisible by 1_000_000)
        // --------------------------------------------------------------------
        Timestamp tsNanos = Timestamp.valueOf("2023-01-02 12:34:56");
        tsNanos.setNanos(123_456_789); // 123.456789 ms
        String resultNanos = TimestampConversions.toString(tsNanos, mockConverter);
        assertEquals("Nanosecond formatting failed",
                     expectedFormatter.apply(tsNanos), resultNanos);
    }
}
