package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.MonthDay;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonthDayConversionsTest {

    /** --------------------------------------------------------------------
     *  List of public (package‑visible) methods in {@code MonthDayConversions}
     *  --------------------------------------------------------------------
     *  1. static Map toMap(Object from, Converter converter)
     * -------------------------------------------------------------------- */
    
    /** --------------------------------------------------------------
     *  Basic happy‑path test for {@code toMap}
     *  -------------------------------------------------------------- */
    @Test
    public void testToMapBasic() {
        MonthDay md = MonthDay.of(12, 25); // Christmas
        Map<String, Object> result = MonthDayConversions.toMap(md, null);

        // Result should be a CompactLinkedMap (subclass of Map)
        assertTrue("Result should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // Expected keys
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertTrue(result.containsKey("day"));
        assertTrue(result.containsKey("month"));

        // Expected values
        assertEquals(25, result.get("day"));
        assertEquals(12, result.get("month"));
    }

    /** --------------------------------------------------------------
     *  Verify that a leap‑day MonthDay is handled correctly
     *  -------------------------------------------------------------- */
    @Test
    public void testToMapLeapDay() {
        MonthDay leap = MonthDay.of(2, 29); // Feb 29 (valid for leap years)
        Map<String, Object> map = MonthDayConversions.toMap(leap, null);
        assertEquals(29, map.get("day"));
        assertEquals(2,  map.get("month"));
    }

    /** --------------------------------------------------------------
     *  Edge case: {@code from} is null – should throw NullPointerException
     *  -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMapFromNull() {
        MonthDayConversions.toMap(null, null);
    }

    /** --------------------------------------------------------------
     *  Edge case: {@code from} is not a MonthDay – should throw ClassCastException
     *  -------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToMapFromWrongType() {
        String notMonthDay = "2023-01-01";
        MonthDayConversions.toMap(notMonthDay, null);
    }

    /** --------------------------------------------------------------
     *  Verify that a non‑null but unused {@code Converter} does not affect output
     *  -------------------------------------------------------------- */
    @Test
    public void testToMapWithConverterInstance() {
        // Create a minimal Converter instance – the actual conversion logic is irrelevant
        Converter converter = new Converter(new ConverterOptions());

        MonthDay md = MonthDay.of(7, 4); // Independence Day
        Map<String, Object> map = MonthDayConversions.toMap(md, converter);
        assertEquals(4, map.get("day"));
        assertEquals(7, map.get("month"));
    }

    /** --------------------------------------------------------------
     *  Ensure the returned map is mutable (can add a new entry)
     *  -------------------------------------------------------------- */
    @Test
    public void testReturnedMapIsMutable() {
        MonthDay md = MonthDay.of(1, 1);
        Map<String, Object> map = MonthDayConversions.toMap(md, null);
        map.put("extra", "value");
        assertEquals("value", map.get("extra"));
    }
}
