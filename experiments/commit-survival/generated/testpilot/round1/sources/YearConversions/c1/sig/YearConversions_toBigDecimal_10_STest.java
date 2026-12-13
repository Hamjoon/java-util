package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

        // 2. String representation of a year
        BigDecimal resultString = YearConversions.toBigDecimal("1999", mockConverter);
        assertEquals(new BigDecimal("1999"), resultString);

        // 3. Integer (Number) representation
        BigDecimal resultInteger = YearConversions.toBigDecimal(Integer.valueOf(2020), mockConverter);
        assertEquals(new BigDecimal("2020"), resultInteger);

        // 4. Calendar instance with YEAR field set
        Calendar cal = new GregorianCalendar();
        cal.set(Calendar.YEAR, 1985);
        BigDecimal resultCalendar = YearConversions.toBigDecimal(cal, mockConverter);
        assertEquals(new BigDecimal("1985"), resultCalendar);

        // 5. Null input should yield null
        assertNull(YearConversions.toBigDecimal(null, mockConverter));
    }
}
