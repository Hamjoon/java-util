package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toDate_21_SBTest {

    @Test
    public void testToDate() {
        // Use a real Converter instance (the default constructor now requires ConverterOptions)
        Converter converter = new Converter(new ConverterOptions());

        // 1) Convert a map containing date components into a java.util.Date
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("year", 2023);
        dateMap.put("month", Calendar.JUNE); // Calendar months are zero‑based; JUNE == 5
        dateMap.put("day", 15);
        dateMap.put("hour", 13);
        dateMap.put("minute", 45);
        dateMap.put("second", 30);
        dateMap.put("millisecond", 123);

        Date fromMap = MapConversions.toDate(dateMap, converter);

        Calendar expectedCal = Calendar.getInstance();
        expectedCal.setLenient(false);
        expectedCal.set(2023, Calendar.JUNE, 15, 13, 45, 30);
        expectedCal.set(Calendar.MILLISECOND, 123);
        Date expectedDate = expectedCal.getTime();

        assertEquals("Map should be converted to the expected Date", expectedDate, fromMap);

        // 2) Passing a Date instance should return the same instance (no conversion)
        Date now = new Date();
        Date fromDate = MapConversions.toDate(now, converter);
        assertSame("When a Date is supplied, the same instance should be returned", now, fromDate);

        // 3) Null input should yield null output
        assertNull("Null input must produce null output", MapConversions.toDate(null, converter));
    }
}
