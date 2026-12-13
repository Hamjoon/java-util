package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toMonthDay_33_STest {

    @Test
    public void testToMonthDay() {
        // a Converter instance is required – the library provides a default implementation
        Converter converter = new Converter();

        // 1) Convert from a map containing "month" and "day" entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("month", 12);
        map.put("day", 25);
        MonthDay fromMap = MapConversions.toMonthDay(map, converter);
        assertEquals(MonthDay.of(12, 25), fromMap);

        // 2) Convert from a String in the ISO‑like format "MM-dd"
        MonthDay fromString = MapConversions.toMonthDay("12-25", converter);
        assertEquals(MonthDay.of(12, 25), fromString);

        // 3) Verify that an unsupported type results in an IllegalArgumentException
        try {
            MapConversions.toMonthDay(12345, converter);
            fail("Expected IllegalArgumentException for unsupported input type");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
