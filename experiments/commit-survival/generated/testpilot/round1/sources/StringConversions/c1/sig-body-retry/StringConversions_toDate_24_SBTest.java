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
        // Create a non‑null Converter instance – the implementation only needs to provide
        // a non‑null options map (the default constructor does that).
        Converter converter = new Converter();

        // 1. Null input should return null (converter must be non‑null to avoid NPE)
        assertNull("Null source should produce null Date",
                StringConversions.toDate(null, converter));

        // 2. Passing a java.util.Date should return the same instance (or an equal Date)
        Date now = new Date();
        Date resultFromDate = StringConversions.toDate(now, converter);
        assertNotNull("Result should not be null for Date input", resultFromDate);
        assertEquals("Date input should be returned unchanged", now, resultFromDate);

        // 3. Passing a ZonedDateTime should be converted to an equivalent java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        Date expectedFromZdt = Date.from(zdt.toInstant());
        Date resultFromZdt = StringConversions.toDate(zdt, converter);
        assertNotNull("Result should not be null for ZonedDateTime input", resultFromZdt);
        assertEquals("ZonedDateTime should be correctly converted to Date",
                expectedFromZdt, resultFromZdt);
    }
}
