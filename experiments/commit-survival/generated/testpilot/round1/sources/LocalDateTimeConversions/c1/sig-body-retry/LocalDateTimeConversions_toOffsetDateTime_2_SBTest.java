package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

/**
 * Tests for {@link LocalDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toOffsetDateTime_2_SBTest {

    /**
     * Minimal stub that mimics the real {@code Options} class used by the library.
     * Only the {@code getTimeZone()} method is required for this test.
     */
    static class Options {
        private final TimeZone timeZone;

        Options(TimeZone timeZone) {
            this.timeZone = timeZone;
        }

        public TimeZone getTimeZone() {
            return timeZone;
        }
    }

    @Test
    public void testToOffsetDateTime() {
        // Arrange ------------------------------------------------------------
        // A known LocalDateTime value
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);

        // Use a fixed time‑zone (GMT+02:00) – its offset is always +7200 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        // Create a simple Options instance that returns the above TimeZone
        Options stubOptions = new Options(tz);

        // Mock the Converter to return the stubbed Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(stubOptions);

        // Act ----------------------------------------------------------------
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);

        // Expected OffsetDateTime using the same offset as the TimeZone
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);

        // Assert -------------------------------------------------------------
        // The whole OffsetDateTime should match the expected value
        assertEquals("OffsetDateTime conversion did not produce the expected result",
                     expected, result);

        // Additionally verify that the offset seconds are exactly 7200 (2 hours)
        assertThat("Offset seconds differ from the TimeZone offset",
                   result.getOffset().getTotalSeconds(),
                   Matchers.is(7200));
    }
}
