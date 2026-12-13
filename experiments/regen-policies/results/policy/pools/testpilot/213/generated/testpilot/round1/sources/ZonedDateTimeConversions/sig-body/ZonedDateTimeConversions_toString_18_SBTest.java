package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toString_18_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,          // year, month, day
                15, 30, 45, 123456789, // hour, minute, second, nano
                ZoneId.of("UTC")       // zone
        );

        // Expected ISO‑8601 string according to the formatter used in the conversion method
        String expected = zdt.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);

        // The Converter argument is not used by the method, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        String actual = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert: the returned string must match the expected ISO representation
        assertEquals("The ISO‑8601 string produced by ZonedDateTimeConversions.toString is incorrect",
                     expected, actual);
    }
}
