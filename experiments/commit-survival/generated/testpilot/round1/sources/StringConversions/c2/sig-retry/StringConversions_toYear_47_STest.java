package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.Calendar;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toYear(Object, Converter)}.
 */
public class StringConversions_toYear_47_STest {

    @Test
    public void testToYear() {
        // Create a mock Converter – the implementation of toYear does not rely on it for the
        // simple cases we are testing, but the method signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a numeric String to a Year.
        Year fromString = StringConversions.toYear("2020", mockConverter);
        assertEquals("String \"2020\" should be converted to Year.of(2020)", Year.of(2020), fromString);

        // 2. Convert a numeric value supplied as a String (the method only accepts String for numeric conversion).
        Year fromNumericString = StringConversions.toYear("1995", mockConverter);
        assertEquals("String \"1995\" should be converted to Year.of(1995)", Year.of(1995), fromNumericString);

        // 3. Pass an existing Year – the same instance should be returned.
        Year originalYear = Year.of(2005);
        Year fromYear = StringConversions.toYear(originalYear, mockConverter);
        assertSame("Passing a Year should return the same instance", originalYear, fromYear);

        // 4. Convert a java.util.Date to a Year (year extracted from the date).
        Calendar cal = Calendar.getInstance();
        cal.set(2010, Calendar.JUNE, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        Year fromDate = StringConversions.toYear(date, mockConverter);
        assertEquals("Date representing 2010‑06‑15 should be converted to Year.of(2010)", Year.of(2010), fromDate);
    }
}
