package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class LocalDateTimeConversions_toString_19_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a known LocalDateTime instance
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000); // 123 ms
        // Expected string according to ISO_LOCAL_DATE_TIME (fraction trimmed)
        String expected = dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert: verify the formatted string matches expectation
        assertEquals("The formatted LocalDateTime string should match ISO_LOCAL_DATE_TIME output", expected, result);
    }
}
