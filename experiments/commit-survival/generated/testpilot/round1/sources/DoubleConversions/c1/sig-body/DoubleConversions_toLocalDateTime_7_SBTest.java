package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Prepare a ZonedDateTime in UTC
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // Conversion from ZonedDateTime should yield its LocalDateTime part
        LocalDateTime fromZoned = DoubleConversions.toLocalDateTime(zoned, null);
        assertEquals("Conversion from ZonedDateTime failed", expected, fromZoned);

        // Conversion from an already‑LocalDateTime should return the same instance (or an equal value)
        LocalDateTime original = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        LocalDateTime fromLocal = DoubleConversions.toLocalDateTime(original, null);
        assertEquals("Conversion from LocalDateTime failed", original, fromLocal);

        // Verify that a null input returns null (the method should handle null gracefully)
        assertNull("Conversion of null should return null", DoubleConversions.toLocalDateTime(null, null));

        // Verify that a mock Converter is not required for these simple types
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        LocalDateTime fromZonedWithMock = DoubleConversions.toLocalDateTime(zoned, mockConverter);
        assertEquals("Conversion with mock Converter failed", expected, fromZonedWithMock);
    }
}
