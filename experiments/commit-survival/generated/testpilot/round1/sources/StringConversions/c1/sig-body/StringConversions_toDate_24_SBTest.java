package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 */
public class StringConversions_toDate_24_SBTest {

    @Test
    public void testToDate() {
        // 1. Null input should return null
        assertNull("Null source should produce null Date", StringConversions.toDate(null, null));

        // 2. Passing a java.util.Date should return the same instance (or an equal Date)
        Date now = new Date();
        Date resultFromDate = StringConversions.toDate(now, null);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Date input should be returned unchanged", now, resultFromDate);

        // 3. Passing a ZonedDateTime should be converted to an equivalent java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        Date expectedFromZdt = Date.from(zdt.toInstant());
        Date resultFromZdt = StringConversions.toDate(zdt, null);
        assertNotNull("Result should not be null for ZonedDateTime input", resultFromZdt);
        assertEquals("ZonedDateTime should be correctly converted to Date", expectedFromZdt, resultFromZdt);
    }
}
