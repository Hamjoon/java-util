package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_16_STest {

    @Test
    public void testToStringReturnsLocalDateTimeString() {
        // Arrange
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String actual = LocalDateTimeConversions.toString(ldt, mockConverter);

        // Assert
        String expected = "2023-05-10T15:30:45.123456789";
        assertEquals(
                "LocalDateTimeConversions.toString should return the ISO‑8601 representation of the LocalDateTime",
                expected,
                actual);

        // Verify that the converter is not used by this implementation
        Mockito.verifyNoInteractions(mockConverter);
    }
}
