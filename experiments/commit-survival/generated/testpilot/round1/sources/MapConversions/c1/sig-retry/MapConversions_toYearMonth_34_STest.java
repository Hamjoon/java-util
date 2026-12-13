package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.YearMonth;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toYearMonth(Object, Converter)}.
 */
public class MapConversions_toYearMonth_34_STest {

    @Test
    public void testToYearMonth() {
        // -----------------------------------------------------------------
        // 1. Convert from a valid ISO‑8601 string using a Converter that knows
        //    how to turn a String into a YearMonth.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // conversion of a String to YearMonth (used for the ISO‑8601 case)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(YearMonth.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof String) {
                       return YearMonth.parse((String) arg);
                   }
                   return null;
               });

        // conversion of a String to Integer (used for the "year" entry in a Map)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Integer.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   if (arg instanceof String) {
                       return Integer.valueOf((String) arg);
                   }
                   return arg; // already an Integer – just return it
               });

        YearMonth fromString = MapConversions.toYearMonth("2021-12", mockConverter);
        assertEquals(YearMonth.of(2021, 12), fromString);

        // -----------------------------------------------------------------
        // 2. Pass a YearMonth instance – should be returned unchanged.
        // -----------------------------------------------------------------
        YearMonth original = YearMonth.of(2020, 5);
        YearMonth fromYearMonth = MapConversions.toYearMonth(original, null);
        assertSame("YearMonth instance should be returned as‑is", original, fromYearMonth);

        // -----------------------------------------------------------------
        // 3. Convert from a java.util.Date (year/month derived from the date).
        // -----------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.set(2019, Calendar.AUGUST, 23, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        YearMonth fromDate = MapConversions.toYearMonth(date, null);
        assertEquals(YearMonth.of(2019, 8), fromDate);

        // -----------------------------------------------------------------
        // 4. Convert from a Map containing "year" and "month" entries.
        // -----------------------------------------------------------------
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put("year", "2018");   // as String – will be converted to Integer by mockConverter
        map.put("month", 4);       // as Integer – already suitable

        YearMonth fromMap = MapConversions.toYearMonth(map, mockConverter);
        assertEquals(YearMonth.of(2018, 4), fromMap);
    }
}
