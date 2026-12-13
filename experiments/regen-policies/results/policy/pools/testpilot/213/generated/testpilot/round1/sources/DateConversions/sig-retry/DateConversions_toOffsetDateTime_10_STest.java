package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class DateConversions_toOffsetDateTime_10_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a java.util.Date representing the epoch start
        Date epochDate = new Date(0L);
        // The OffsetDateTime we expect the conversion to produce
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);

        // Mock a Converter that will be used by DateConversions
        @SuppressWarnings("unchecked")
        Converter converter = mock(Converter.class);

        // Mock the ConverterOptions that the Converter returns – the method under test
        // accesses converter.getOptions().getZoneId(), so we must provide a non‑null
        // options object with a valid ZoneId.
        ConverterOptions options = mock(ConverterOptions.class);
        when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        when(converter.getOptions()).thenReturn(options);

        // Configure the mock to return the expected OffsetDateTime when asked to convert the Date
        when(converter.convert(eq(epochDate), eq(OffsetDateTime.class))).thenReturn(expected);

        // Act: invoke the method under test
        OffsetDateTime actual = DateConversions.toOffsetDateTime(epochDate, converter);

        // Assert: the result should be exactly the instance supplied by the mock
        assertSame("The returned OffsetDateTime should be the one provided by the mock Converter",
                expected, actual);

        // Verify that the converter was called exactly once with the correct arguments
        verify(converter, times(1)).convert(eq(epochDate), eq(OffsetDateTime.class));
        verifyNoMoreInteractions(converter);
    }
}
