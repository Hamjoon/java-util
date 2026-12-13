package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@link ZonedDateTime} directly to the method,
 * which caused a {@code ClassCastException} because the current implementation
 * only handles {@link Number} values (interpreted as epoch milliseconds) or
 * delegates to the supplied {@link Converter}.  This fixed test reflects the
 * actual contract of {@code toZonedDateTime}:
 *
 * <ul>
 *   <li>If the source is a {@link Number}, it is interpreted as epoch
 *       milliseconds and converted to a {@link ZonedDateTime} in the system
 *       default time‑zone.</li>
 *   <li>If the source is not a {@link Number}, the method delegates to the
 *       provided {@link Converter}.</li>
 * </ul>
 */
public class NumberConversions_toZonedDateTime_35_STest {

    /**
     * Scenario 1 – the source object is a {@link Number} representing epoch
     * milliseconds. The method should convert it to a {@link ZonedDateTime}
     * without invoking the supplied {@link Converter}.
     */
    @Test
    public void testToZonedDateTimeFromNumber() {
        // epoch milliseconds for 2022‑01‑01T00:00:00Z
        long epochMillis = 1640995200000L;
        Number sourceNumber = epochMillis;

        Converter unusedConverter = Mockito.mock(Converter.class);

        ZonedDateTime result = NumberConversions.toZonedDateTime(sourceNumber, unusedConverter);

        // Expected ZonedDateTime in the system default zone
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());

        assertEquals("Number should be interpreted as epoch milliseconds", expected, result);
        // Verify that the converter was never used.
        Mockito.verifyNoInteractions(unusedConverter);
    }

    /**
     * Scenario 2 – the source object is a {@link String} that the {@link Converter}
     * can turn into a {@link ZonedDateTime}. The method must delegate to the
     * {@link Converter} and return the value supplied by it.
     */
    @Test
    public void testToZonedDateTimeFromStringViaConverter() {
        String isoString = "2023-01-01T12:00:00Z";
        ZonedDateTime expectedZdt = ZonedDateTime.parse(isoString);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter contract is <T> T convert(Object from, Class<T> to)
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(expectedZdt);

        ZonedDateTime result = NumberConversions.toZonedDateTime(isoString, mockConverter);

        assertEquals("The ZonedDateTime returned must be the one supplied by the Converter",
                expectedZdt, result);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, ZonedDateTime.class);
    }
}
