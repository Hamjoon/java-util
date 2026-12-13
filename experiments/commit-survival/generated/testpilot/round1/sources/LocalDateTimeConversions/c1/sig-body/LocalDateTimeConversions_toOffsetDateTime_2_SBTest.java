package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Options;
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

    @Test
    public void testToOffsetDateTime() {
        // Arrange ------------------------------------------------------------
        // A known LocalDateTime value
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);

        // Use a fixed time‑zone (GMT+02:00) – its offset is always +7200 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        // Mock the Options object to return the above TimeZone
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act ----------------------------------------------------------------
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);

        // Expected OffsetDateTime using the same offset as the TimeZone
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);

        // Assert -------------------------------------------------------------
        // The whole OffsetDateTime should match the expected value
        assertEquals("OffsetDateTime conversion did not produce the expected result", expected, result);

        // Additionally verify that the offset seconds are exactly 7200 (2 hours)
        assertThat("Offset seconds differ from the TimeZone offset",
                result.getOffset().getTotalSeconds(),
                Matchers.is(7200));
    }
}
