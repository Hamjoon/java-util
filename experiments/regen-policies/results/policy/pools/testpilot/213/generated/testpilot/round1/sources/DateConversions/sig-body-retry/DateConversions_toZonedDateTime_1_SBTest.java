package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests the {@code DateConversions.toZonedDateTime(Object, Converter)} method.
 */
public class DateConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        long epochMilli = 1622505600000L; // 2021-06-01T00:00:00Z
        Date date = new Date(epochMilli);

        // Mock the Options object that the Converter returns
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Mock the Converter itself
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        ZonedDateTime result = DateConversions.toZonedDateTime(date, mockConverter);

        // Assert: the result should be the same instant expressed in the mocked zone
        ZonedDateTime expected = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.of("America/New_York"));
        assertEquals("The ZonedDateTime should be correctly converted using the Converter's ZoneId",
                     expected, result);
    }
}
