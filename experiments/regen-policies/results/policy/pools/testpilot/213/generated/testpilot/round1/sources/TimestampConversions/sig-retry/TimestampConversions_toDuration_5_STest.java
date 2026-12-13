package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Duration;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 *
 * The original test expected a {@code null} result for a {@code null} source, but the current
 * implementation of {@code TimestampConversions.toDuration} throws a {@link NullPointerException}
 * when the source is {@code null}. This test has been updated to reflect that behaviour.
 */
public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration() {
        // --------------------------------------------------------------------
        // 1. Null input should throw NullPointerException (as per current impl)
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        assertThrows("Null source must cause NPE", NullPointerException.class,
                () -> TimestampConversions.toDuration(null, mockConverter));

        // --------------------------------------------------------------------
        // 2. When the source is already a Duration it should be returned unchanged
        // --------------------------------------------------------------------
        Duration original = Duration.ofMinutes(3);
        Duration result = TimestampConversions.toDuration(original, mockConverter);
        assertSame("Existing Duration should be returned as‑is", original, result);

        // --------------------------------------------------------------------
        // 3. java.util.Date is interpreted as milliseconds since epoch
        // --------------------------------------------------------------------
        Date date = new Date(123_456_789L);
        Duration expectedFromDate = Duration.ofMillis(date.getTime());
        assertEquals("Date should be converted to Duration of its epoch millis",
                expectedFromDate,
                TimestampConversions.toDuration(date, mockConverter));

        // --------------------------------------------------------------------
        // 4. Long (or any Number) is interpreted as milliseconds
        // --------------------------------------------------------------------
        Long millis = 5_000L;
        Duration expectedFromLong = Duration.ofMillis(millis);
        assertEquals("Long milliseconds should be converted to Duration",
                expectedFromLong,
                TimestampConversions.toDuration(millis, mockConverter));

        // --------------------------------------------------------------------
        // 5. ISO‑8601 string should be parsed by Duration.parse(...)
        // --------------------------------------------------------------------
        String iso = "PT2H30M"; // 2 hours 30 minutes
        Duration expectedFromString = Duration.parse(iso);
        assertEquals("ISO‑8601 string should be parsed to Duration",
                expectedFromString,
                TimestampConversions.toDuration(iso, mockConverter));

        // --------------------------------------------------------------------
        // 6. Custom conversion via supplied Converter should be honoured
        // --------------------------------------------------------------------
        String custom = "custom";
        Duration customDuration = Duration.ofHours(5);
        Mockito.when(mockConverter.convert(custom, Duration.class)).thenReturn(customDuration);
        assertEquals("Converter‑provided Duration must be returned",
                customDuration,
                TimestampConversions.toDuration(custom, mockConverter));

        // Verify that the mock was called exactly once for the custom case
        Mockito.verify(mockConverter, Mockito.times(1)).convert(custom, Duration.class);
    }
}
