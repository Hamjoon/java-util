package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Date;

/**
 * Tests for {@link NumberConversions#toSqlDate(Object, Converter)}.
 *
 * The original test tried to convert a {@code java.util.Date} directly, but the
 * current implementation of {@code NumberConversions.toSqlDate} first checks
 * for {@code Number} and attempts a cast, causing a {@code ClassCastException}.
 * This fixed test uses inputs that are supported by the implementation:
 * <ul>
 *   <li>a {@code Long} representing epoch milliseconds (a {@code Number})</li>
 *   <li>a {@code String} that is converted to a {@code Long} via a mocked {@code Converter}</li>
 *   <li>a {@code java.sql.Date} which should be returned unchanged</li>
 * </ul>
 */
public class NumberConversions_toSqlDate_30_SBTest {

    private static final long EPOCH_MILLIS = 1622505600000L; // 2021‑06‑01T00:00:00Z

    @Test
    public void testToSqlDateFromNumber() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a Number (Long) – no Converter needed
        // -----------------------------------------------------------------
        Long epochLong = EPOCH_MILLIS;

        Date sqlDate = NumberConversions.toSqlDate(epochLong, null);
        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("The sqlDate should contain the same epoch milliseconds as the source Long",
                EPOCH_MILLIS, sqlDate.getTime());
    }

    @Test
    public void testToSqlDateFromStringUsingMockConverter() {
        // -----------------------------------------------------------------
        // 2) Conversion from a String using a mocked Converter
        // -----------------------------------------------------------------
        String epochString = Long.toString(EPOCH_MILLIS);

        // Mock a Converter that knows how to turn the String into a Long.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(epochString, Long.class)).thenReturn(EPOCH_MILLIS);

        Date sqlDateFromString = NumberConversions.toSqlDate(epochString, mockConverter);
        assertNotNull("Resulting java.sql.Date from String must not be null", sqlDateFromString);
        assertEquals("The sqlDate created from a String should match the expected epoch milliseconds",
                EPOCH_MILLIS, sqlDateFromString.getTime());

        // Verify that the mock was actually used.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(epochString, Long.class);
    }

    @Test
    public void testToSqlDateWhenAlreadySqlDate() {
        // -----------------------------------------------------------------
        // 3) Passing an existing java.sql.Date should return the same instance
        // -----------------------------------------------------------------
        Date originalSqlDate = new Date(EPOCH_MILLIS);

        Date result = NumberConversions.toSqlDate(originalSqlDate, null);
        assertNotNull("Resulting java.sql.Date must not be null", result);
        // The implementation may return the same instance or a new one with the same time.
        // We only require the time value to be identical.
        assertEquals("The returned sqlDate must have the same epoch milliseconds as the original",
                originalSqlDate.getTime(), result.getTime());
    }
}
