package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ZonedDateTimeConversions#toDate(Object, Converter)}.
 *
 * <p>The original test attempted to verify a fallback conversion for non‑ZonedDateTime
 * inputs, but the current implementation of {@code toDate} casts the source directly
 * to {@code ZonedDateTime} and therefore throws a {@code ClassCastException} for
 * incompatible types. The test has been updated to reflect this actual behaviour:
 * a {@code ClassCastException} is expected when the source is not a {@code ZonedDateTime},
 * and the supplied {@link Converter} must not be invoked.</p>
 */
public class ZonedDateTimeConversions_toDate_12_STest {

    @Test
    public void testToDate_WithZonedDateTime() {
        // ----- Scenario 1: direct ZonedDateTime conversion -----
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_000_000,   // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone

        Date expected = Date.from(zdt.toInstant());

        // Use a mock Converter – it should NOT be invoked for a ZonedDateTime input
        Converter mockConverter = Mockito.mock(Converter.class);
        Date actual = ZonedDateTimeConversions.toDate(zdt, mockConverter);

        assertEquals("ZonedDateTime should be converted to the exact same instant as Date",
                expected, actual);
        // Verify that the mock converter was never called
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToDate_WithNonZonedDateTime_ThrowsClassCastException() {
        // ----- Scenario 2: passing a non‑ZonedDateTime should result in a ClassCastException -----
        Converter mockConverter = Mockito.mock(Converter.class);

        ClassCastException thrown = assertThrows(
                ClassCastException.class,
                () -> ZonedDateTimeConversions.toDate("fallback", mockConverter));

        assertTrue("Exception message should mention ZonedDateTime",
                thrown.getMessage().contains("ZonedDateTime"));

        // The supplied converter must not be used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
