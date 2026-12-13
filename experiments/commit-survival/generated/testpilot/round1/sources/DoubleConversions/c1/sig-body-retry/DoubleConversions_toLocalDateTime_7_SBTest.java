package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@link ZonedDateTime} directly to the method,
 * which expects a {@link Double} (epoch seconds) or a {@link LocalDateTime}.  This caused a
 * {@code ClassCastException}.  The fixed test now supplies the correct input types and
 * verifies the expected behaviour.
 */
public class DoubleConversions_toLocalDateTime_7_SBTest {

    @Test
    public void testToLocalDateTime_FromDouble() {
        // Prepare a ZonedDateTime in UTC and obtain its epoch‑second value as a Double
        ZonedDateTime zoned = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        double epochSeconds = zoned.toInstant().getEpochSecond(); // whole seconds, no fraction
        Double epochSecondsObj = Double.valueOf(epochSeconds);

        // Expected LocalDateTime (the same instant, but without zone information)
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);

        // Conversion from Double (epoch seconds) should yield the correct LocalDateTime
        LocalDateTime fromDouble = DoubleConversions.toLocalDateTime(epochSecondsObj, null);
        assertEquals("Conversion from Double (epoch seconds) failed", expected, fromDouble);
    }

    @Test
    public void testToLocalDateTime_FromLocalDateTime() {
        // Conversion from an already‑LocalDateTime should return an equal value
        LocalDateTime original = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        LocalDateTime fromLocal = DoubleConversions.toLocalDateTime(original, null);
        assertEquals("Conversion from LocalDateTime failed", original, fromLocal);
    }

    @Test
    public void testToLocalDateTime_NullInput() {
        // Verify that a null input returns null (the method should handle null gracefully)
        assertNull("Conversion of null should return null", DoubleConversions.toLocalDateTime(null, null));
    }

    @Test
    public void testToLocalDateTime_WithMockConverter() {
        // Verify that a mock Converter is not required for these simple types
        ZonedDateTime zoned = ZonedDateTime.of(2024, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        double epochSeconds = zoned.toInstant().getEpochSecond();
        Double epochSecondsObj = Double.valueOf(epochSeconds);
        LocalDateTime expected = LocalDateTime.of(2024, 1, 1, 12, 0, 0);

        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime fromDoubleWithMock = DoubleConversions.toLocalDateTime(epochSecondsObj, mockConverter);
        assertEquals("Conversion with mock Converter failed", expected, fromDoubleWithMock);
    }
}
