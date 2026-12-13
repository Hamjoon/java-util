package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_11_STest {

    @Test
    public void testToDateFromOffsetDateTime() {
        // Arrange – a mock Converter (the method under test does not use it for the
        // supported types, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert an OffsetDateTime (UTC) to java.util.Date
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        Date expected = Date.from(odt.toInstant());

        Date actual = OffsetDateTimeConversions.toDate(odt, mockConverter);

        assertNotNull("Conversion from OffsetDateTime should not return null", actual);
        assertEquals("Date produced from OffsetDateTime does not match expected instant",
                expected.getTime(), actual.getTime());
    }

    @Test
    public void testToDateWithDateThrowsClassCastException() {
        Converter mockConverter = Mockito.mock(Converter.class);
        Date date = new Date();

        // The current implementation casts the source to OffsetDateTime, so passing a Date
        // should result in a ClassCastException.
        assertThrows(ClassCastException.class,
                () -> OffsetDateTimeConversions.toDate(date, mockConverter));
    }

    @Test
    public void testToDateWithNullReturnsNull() {
        Converter mockConverter = Mockito.mock(Converter.class);
        assertNull("Conversion of null should return null",
                OffsetDateTimeConversions.toDate(null, mockConverter));
    }
}
