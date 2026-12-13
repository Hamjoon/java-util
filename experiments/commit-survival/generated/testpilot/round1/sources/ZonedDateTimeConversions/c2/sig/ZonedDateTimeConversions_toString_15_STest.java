package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link ZonedDateTimeConversions#toString(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange – a specific ZonedDateTime instance and a mock Converter
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York"));
        String expected = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ZonedDateTime to a String
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the result matches the ISO‑8601 representation
        assertEquals("The string representation should match ISO_ZONED_DATE_TIME format",
                expected, result);

        // Verify – the Converter should not be consulted for a ZonedDateTime instance
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check – null input should yield null output
        assertNull("Null input must produce null output",
                ZonedDateTimeConversions.toString(null, mockConverter));
    }
}
