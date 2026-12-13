package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;
import static org.mockito.Mockito.*;

public class DateConversions_toOffsetDateTime_10_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a UTC zone
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        Date date = Date.from(instant);                     // DateConversions expects a java.util.Date
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the method under test
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, mockConverter);

        // Assert: the result should be the instant interpreted in UTC
        OffsetDateTime expected = OffsetDateTime.ofInstant(instant, ZoneId.of("UTC"));
        assertEquals("OffsetDateTime should match the expected UTC value", expected, result);

        // Verify interaction with the mock
        verify(mockConverter, times(1)).getOptions();
        verify(mockOptions, times(1)).getZoneId();
    }
}
