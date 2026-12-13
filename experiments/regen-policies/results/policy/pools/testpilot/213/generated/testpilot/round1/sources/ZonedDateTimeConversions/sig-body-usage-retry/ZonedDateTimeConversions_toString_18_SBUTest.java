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
public class ZonedDateTimeConversions_toString_18_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 123456789, // hour, minute, second, nano
                ZoneId.of("America/New_York") // zone with daylight‑saving rules
        );

        // Expected string using the same formatter the method uses
        String expected = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);

        // Create a mock Converter – the method does not use it, but we must supply one
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert: the formatted string matches the ISO‑ZONED‑DATE‑TIME representation
        assertEquals("The formatted ZonedDateTime string should match ISO_ZONED_DATE_TIME", expected, actual);

        // Verify that the converter was not interacted with (method should ignore it)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
