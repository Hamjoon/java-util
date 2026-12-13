package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToStringReturnsLocalDateTimeString() {
        // Arrange: create a LocalDateTime instance (the converter is not used by the method)
        LocalDateTime dateTime = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Converter unusedConverter = mock(Converter.class);   // kept only to match the method signature

        // Act: invoke the method under test
        String result = LocalDateTimeConversions.toString(dateTime, unusedConverter);

        // Assert: the method should return the standard ISO‑8601 representation of the LocalDateTime
        assertEquals("2023-01-01T12:34:56", result);
    }

    @Test
    public void testToStringWithNullReturnsNull() {
        // Arrange
        Converter unusedConverter = mock(Converter.class);

        // Act
        String result = LocalDateTimeConversions.toString(null, unusedConverter);

        // Assert
        assertNull(result);
    }
}
