package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Options;          // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.time.ZoneId;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // ----- arrange -------------------------------------------------------
        // Mock the Options object to always return UTC.
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock the Converter to return the mocked Options.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Timestamp with whole‑seconds precision (nanos == 0)
        Timestamp tsSeconds = Timestamp.valueOf("2023-01-02 15:04:05");

        // Timestamp with millisecond precision (nanos % 1_000_000 == 0)
        Timestamp tsMillis = Timestamp.valueOf("2023-01-02 15:04:05");
        tsMillis.setNanos(123_000_000); // 123 ms

        // Timestamp with nanosecond precision (nanos not divisible by 1_000_000)
        Timestamp tsNanos = Timestamp.valueOf("2023-01-02 15:04:05");
        tsNanos.setNanos(123_456_789); // 123.456789 ms

        // ----- act -----------------------------------------------------------
        String resultSeconds = TimestampConversions.toString(tsSeconds, mockConverter);
        String resultMillis   = TimestampConversions.toString(tsMillis,   mockConverter);
        String resultNanos    = TimestampConversions.toString(tsNanos,    mockConverter);

        // ----- assert ---------------------------------------------------------
        // For UTC the offset pattern "XXX" renders as "Z".
        assertEquals("2023-01-02T15:04:05Z",               resultSeconds);
        assertEquals("2023-01-02T15:04:05.123Z",           resultMillis);
        assertEquals("2023-01-02T15:04:05.123456789Z",    resultNanos);
    }
}
