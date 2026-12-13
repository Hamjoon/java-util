package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;

public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a mock Converter that knows how to convert a specific ISO‑8601 string
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "2023-05-10T12:30:00Z";
        ZonedDateTime expected = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(Mockito.eq(isoString), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expected);

        // Act: invoke the static method under test
        ZonedDateTime actual = DateConversions.toZonedDateTime(isoString, mockConverter);

        // Assert: the result is exactly what the mock supplied
        assertEquals("The ZonedDateTime returned should be the one supplied by the mock Converter",
                     expected, actual);
        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, ZonedDateTime.class);
    }
}
