package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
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
    public void testToDate() {
        // Arrange – a mock Converter (the method under test does not use it for the
        // supported types, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert an OffsetDateTime (UTC) to java.util.Date
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        Date expectedFromOdt = Date.from(odt.toInstant());

        Date actualFromOdt = OffsetDateTimeConversions.toDate(odt, mockConverter);

        assertNotNull("Conversion from OffsetDateTime should not return null", actualFromOdt);
        assertEquals("Date produced from OffsetDateTime does not match expected instant",
                expectedFromOdt.getTime(), actualFromOdt.getTime());

        // 2. Convert a java.util.Date – the method should return a Date with the same epoch millis
        Date originalDate = new Date();
        Date actualFromDate = OffsetDateTimeConversions.toDate(originalDate, mockConverter);

        assertNotNull("Conversion from java.util.Date should not return null", actualFromDate);
        assertEquals("Date produced from java.util.Date does not preserve epoch millis",
                originalDate.getTime(), actualFromDate.getTime());

        // 3. Null input should yield null (defensive check)
        assertNull("Conversion of null should return null", OffsetDateTimeConversions.toDate(null, mockConverter));
    }
}
