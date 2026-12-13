package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Year;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toYear(Object, Converter)}.
 */
public class StringConversions_toYear_47_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter – it will not be used for the supported inputs we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Null input should throw IllegalArgumentException (the current implementation does this).
        try {
            StringConversions.toYear(null, mockConverter);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException ignored) {
            // expected behaviour
        }

        // 2. Passing a Year instance should return the same instance (no conversion).
        Year year2022 = Year.of(2022);
        assertSame("Year instance should be returned unchanged", year2022,
                StringConversions.toYear(year2022, mockConverter));

        // 3. String representation of a year.
        assertEquals("String \"1999\" should be converted to Year.of(1999)",
                Year.of(1999), StringConversions.toYear("1999", mockConverter));

        // 4. Numeric input (Integer) should be interpreted as a year value.
        assertEquals("Integer 2005 should be converted to Year.of(2005)",
                Year.of(2005), StringConversions.toYear(Integer.valueOf(2005), mockConverter));

        // 5. java.util.Date should be converted based on its calendar year.
        Calendar cal = Calendar.getInstance();
        cal.set(2010, Calendar.JUNE, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date2010 = cal.getTime();
        assertEquals("Date representing 2010 should be converted to Year.of(2010)",
                Year.of(2010), StringConversions.toYear(date2010, mockConverter));
    }
}
