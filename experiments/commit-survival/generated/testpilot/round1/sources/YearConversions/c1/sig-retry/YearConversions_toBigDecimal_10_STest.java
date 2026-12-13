package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Calendar;
import java.util.GregorianCalendar;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 */
public class YearConversions_toBigDecimal_10_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.time.Year instance
        Year yearObj = Year.of(2023);
        BigDecimal resultYear = YearConversions.toBigDecimal(yearObj, mockConverter);
        assertEquals(new BigDecimal("2023"), resultYear);

        // 2. Integer (Number) representation
        BigDecimal resultInteger = YearConversions.toBigDecimal(Integer.valueOf(2020), mockConverter);
        assertEquals(new BigDecimal("2020"), resultInteger);

        // 3. Calendar instance with YEAR field set
        Calendar cal = new GregorianCalendar();
        cal.set(Calendar.YEAR, 1985);
        BigDecimal resultCalendar = YearConversions.toBigDecimal(cal, mockConverter);
        assertEquals(new BigDecimal("1985"), resultCalendar);

        // 4. Null input should yield null
        assertNull(YearConversions.toBigDecimal(null, mockConverter));
    }
}
