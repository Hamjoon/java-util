package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Calendar;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 */
public class YearConversions_toInt_3_STest {

    @Test
    public void testToInt() {
        // 1. Direct integer value – should be returned unchanged.
        assertEquals(2021, YearConversions.toInt(2021, null));

        // 2. Numeric string – should be parsed.
        assertEquals(1999, YearConversions.toInt("1999", null));

        // 3. java.util.Date – year extracted from the date.
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(2022, Calendar.MARCH, 15);
        Date date = cal.getTime();
        assertEquals(2022, YearConversions.toInt(date, null));

        // 4. java.time.LocalDate – year extracted from the LocalDate.
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        // Convert LocalDate to java.util.Date because the method works with Object.
        Date localDateAsDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals(2023, YearConversions.toInt(localDateAsDate, null));

        // 5. Null input – defined behaviour is to return 0 (common for numeric converters).
        assertEquals(0, YearConversions.toInt(null, null));

        // 6. Unrecognised type – should delegate to the supplied Converter.
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter<Integer> mockConverter = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(Integer.class))).thenReturn(1999);

        int result = YearConversions.toInt(dummy, mockConverter);
        assertEquals(1999, result);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Integer.class);
    }
}
