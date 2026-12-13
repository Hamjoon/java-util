package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 */
public class YearConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // a mock Converter – the implementation under test does not need any behaviour from it
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.time.Year → its int value converted to long
        Year year = Year.of(2020);
        assertEquals(2020L, YearConversions.toLong(year, converter));

        // 2. java.time.LocalDate → year component
        LocalDate localDate = LocalDate.of(1999, 12, 31);
        assertEquals(1999L, YearConversions.toLong(localDate, converter));

        // 3. String containing a numeric year → parsed long value
        assertEquals(2005L, YearConversions.toLong("2005", converter));

        // 4. Number (Long) → its long value is returned unchanged
        assertEquals(2010L, YearConversions.toLong(Long.valueOf(2010), converter));

        // 5. null input → defined to return 0 for primitive long conversion
        assertEquals(0L, YearConversions.toLong(null, converter));
    }
}
