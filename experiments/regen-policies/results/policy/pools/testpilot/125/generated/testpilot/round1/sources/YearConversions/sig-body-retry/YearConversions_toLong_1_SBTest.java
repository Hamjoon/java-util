package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.time.Year;

/**
 * Tests for {@link YearConversions#toLong(Object, Converter)}.
 */
public class YearConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (the implementation does not use it for the tested inputs)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from a java.time.Year
        assertEquals(2023L, YearConversions.toLong(Year.of(2023), converter));

        // Act & Assert – conversion from an Integer
        assertEquals(2023L, YearConversions.toLong(Integer.valueOf(2023), converter));

        // Act & Assert – conversion from a java.util.Date (year extracted from the Date)
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.JANUARY);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();

        assertEquals(2023L, YearConversions.toLong(date, converter));
    }
}
