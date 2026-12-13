package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.time.YearMonth;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearMonthConversionsTest {

    /** Happy‑path: normal YearMonth */
    @Test
    public void testToMapBasic() {
        YearMonth ym = YearMonth.of(2023, 7);          // July 2023
        Map<String,Object> result = YearMonthConversions.toMap(ym, null);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.containsKey("year"));
        assertTrue(result.containsKey("month"));
        assertEquals(2023, result.get("year"));
        assertEquals(7,    result.get("month"));
    }

    /** Passing a null `from` should raise NullPointerException */
    @Test(expected = NullPointerException.class)
    public void testToMapNullFrom() {
        YearMonthConversions.toMap(null, null);
    }

    /** Passing an object of the wrong type should raise ClassCastException */
    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        YearMonthConversions.toMap("2023-07", null);
    }

    /** The method does not use the Converter, so null is acceptable */
    @Test
    public void testToMapNullConverter() {
        YearMonth ym = YearMonth.of(1999, 12);
        Map<String,Object> result = YearMonthConversions.toMap(ym, null);
        assertEquals(1999, result.get("year"));
        assertEquals(12,   result.get("month"));
    }

    /** Extreme minimum year supported by YearMonth */
    @Test
    public void testToMapExtremeMinYear() {
        YearMonth ym = YearMonth.of(-999_999_999, 1);
        Map<String,Object> result = YearMonthConversions.toMap(ym, null);
        assertEquals(-999_999_999, result.get("year"));
        assertEquals(1,            result.get("month"));
    }

    /** Extreme maximum year supported by YearMonth */
    @Test
    public void testToMapExtremeMaxYear() {
        YearMonth ym = YearMonth.of(999_999_999, 12);
        Map<String,Object> result = YearMonthConversions.toMap(ym, null);
        assertEquals(999_999_999, result.get("year"));
        assertEquals(12,          result.get("month"));
    }

    /** Verify that the concrete implementation returned is CompactLinkedMap */
    @Test
    public void testToMapConcreteType() {
        YearMonth ym = YearMonth.of(2020, 2);
        Map<String,Object> result = YearMonthConversions.toMap(ym, null);
        assertTrue("Result should be a CompactLinkedMap",
                   result instanceof CompactLinkedMap);
    }
}
