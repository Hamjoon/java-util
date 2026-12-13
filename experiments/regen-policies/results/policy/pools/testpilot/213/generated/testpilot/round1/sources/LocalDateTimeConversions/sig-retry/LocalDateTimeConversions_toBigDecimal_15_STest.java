package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.TimeZone;

import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link LocalDateTimeConversions#toBigDecimal(LocalDateTime, Converter)}.
 *
 * The original test passed {@code null} as the {@code Converter} argument which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version supplies a minimal Mockito mock that returns an empty options map.
 */
public class LocalDateTimeConversions_toBigDecimal_15_STest {

    @Test
    public void testToBigDecimal() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1970‑01‑01T00:00:01.123456789 corresponds to 1.123456789 seconds since the epoch
            LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 1, 123_456_789);

            // Create a mock Converter that safely returns an empty options map
            Converter mockConverter = mock(Converter.class);
            when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

            BigDecimal result = LocalDateTimeConversions.toBigDecimal(ldt, mockConverter);

            BigDecimal expected = new BigDecimal("1.123456789");
            assertEquals(
                "Conversion of LocalDateTime to BigDecimal should yield epoch seconds with nanosecond precision",
                expected,
                result
            );

            // Null source should produce null output – still using the mock converter
            assertNull(
                "Null source should return null",
                LocalDateTimeConversions.toBigDecimal(null, mockConverter)
            );
        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
