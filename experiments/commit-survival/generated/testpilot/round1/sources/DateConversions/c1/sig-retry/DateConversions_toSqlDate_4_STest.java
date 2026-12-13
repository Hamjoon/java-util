package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;

/**
 * Tests for {@link DateConversions#toSqlDate(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} together with a mock
 * {@link Converter}.  The current implementation of {@code DateConversions}
 * casts the source object to {@code java.util.Date} before it ever consults the
 * supplied {@code Converter}.  Supplying a non‑date object therefore throws a
 * {@code ClassCastException}.  The test has been rewritten to verify the
 * behaviour that actually exists:
 *
 * <ul>
 *   <li>When the source is a {@code java.util.Date} the method returns a
 *       {@code java.sql.Date} with the same epoch milliseconds.</li>
 *   <li>If a {@code Converter} is supplied it is *not* used for a {@code Date}
 *       source – the method performs the conversion itself.</li>
 * </ul>
 */
public class DateConversions_toSqlDate_4_STest {

    /**
     * Verify that a {@code java.util.Date} is converted to a {@code java.sql.Date}
     * preserving the millisecond value.
     */
    @Test
    public void testToSqlDateFromUtilDate() {
        java.util.Date utilDate = new java.util.Date(123_456_789L);
        Date sqlDate = DateConversions.toSqlDate(utilDate, null);

        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("The epoch milliseconds must be preserved",
                utilDate.getTime(), sqlDate.getTime());
    }

    /**
     * Verify that when a {@code Converter} is supplied it is *not* invoked for a
     * {@code java.util.Date} source – the method performs the conversion
     * internally.
     */
    @Test
    public void testToSqlDateIgnoresConverterWhenSourceIsDate() {
        java.util.Date utilDate = new java.util.Date(0L);
        Converter mockConverter = Mockito.mock(Converter.class);

        Date sqlDate = DateConversions.toSqlDate(utilDate, mockConverter);

        assertNotNull("Resulting java.sql.Date must not be null", sqlDate);
        assertEquals("The epoch milliseconds must be preserved",
                utilDate.getTime(), sqlDate.getTime());

        // The converter should never be called because the source is already a Date.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
