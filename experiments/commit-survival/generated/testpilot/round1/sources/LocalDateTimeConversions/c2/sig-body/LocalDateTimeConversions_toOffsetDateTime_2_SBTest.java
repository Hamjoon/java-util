package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;

import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.anyLong;

/**
 * Tests for {@link LocalDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toOffsetDateTime_2_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange ------------------------------------------------------------
        // A known LocalDateTime value
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);

        // Mock a TimeZone that reports a +02:00 offset (i.e., 7200000 ms)
        TimeZone mockTimeZone = Mockito.mock(TimeZone.class);
        Mockito.when(mockTimeZone.getOffset(anyLong())).thenReturn(2 * 60 * 60 * 1000); // +02:00 in ms

        // Mock the Options object that the Converter returns
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(mockTimeZone);

        // Mock the Converter itself
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act ----------------------------------------------------------------
        OffsetDateTime result = LocalDateTimeConversions.toOffsetDateTime(ldt, mockConverter);

        // Assert -------------------------------------------------------------
        // Expected offset is +02:00
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expected = ldt.atOffset(expectedOffset);

        assertNotNull("Resulting OffsetDateTime should not be null", result);
        assertThat(result, is(equalTo(expected)));
        assertThat(result.getOffset(), is(equalTo(expectedOffset)));
        assertThat(result.toLocalDateTime(), is(equalTo(ldt)));
    }
}
