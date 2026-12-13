package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;

public class PeriodConversionsTest {

    /** Helper to create a simple Converter instance – the Converter is not used by toMap,
     *  but the method signature requires it. */
    private Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithPositiveValues() {
        Period period = Period.of(2, 5, 10); // 2 years, 5 months, 10 days
        Map<String, Object> result = PeriodConversions.toMap(period, createDummyConverter());

        // Verify map type
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // Verify individual entries
        assertEquals(2, result.get(MapConversions.YEARS));
        assertEquals(5, result.get(MapConversions.MONTHS));
        assertEquals(10, result.get(MapConversions.DAYS));
        assertEquals(3, result.size());
    }

    @Test
    public void testToMap_WithZeroPeriod() {
        Period zero = Period.of(0, 0, 0);
        Map<String, Object> map = PeriodConversions.toMap(zero, createDummyConverter());

        assertEquals(Integer.valueOf(0), map.get(MapConversions.YEARS));
        assertEquals(Integer.valueOf(0), map.get(MapConversions.MONTHS));
        assertEquals(Integer.valueOf(0), map.get(MapConversions.DAYS));
    }

    @Test
    public void testToMap_WithNegativeValues() {
        // Period supports negative components
        Period negative = Period.of(-1, -2, -3);
        Map<String, Object> map = PeriodConversions.toMap(negative, createDummyConverter());

        assertEquals(Integer.valueOf(-1), map.get(MapConversions.YEARS));
        assertEquals(Integer.valueOf(-2), map.get(MapConversions.MONTHS));
        assertEquals(Integer.valueOf(-3), map.get(MapConversions.DAYS));
    }

    @Test
    public void testToMap_PreservesInsertionOrder() {
        // The implementation inserts YEARS, then MONTHS, then DAYS.
        Period period = Period.of(1, 2, 3);
        Map<String, Object> map = PeriodConversions.toMap(period, createDummyConverter());

        // Extract the keys via iteration to verify order
        String[] expectedOrder = {MapConversions.YEARS, MapConversions.MONTHS, MapConversions.DAYS};
        int index = 0;
        for (String key : map.keySet()) {
            assertEquals("Key order should be " + expectedOrder[index], expectedOrder[index], key);
            index++;
        }
        assertEquals("Exactly three keys should be present", 3, index);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithInvalidSourceThrows() {
        // Pass an object that is not a Period – expect a ClassCastException
        Object notAPeriod = "I am not a Period";
        PeriodConversions.toMap(notAPeriod, createDummyConverter());
    }

    @Test
    public void testToMap_WithNullConverterIsAccepted() {
        // The method does not use the Converter argument, so null is allowed.
        Period period = Period.of(3, 0, 1);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        assertEquals(Integer.valueOf(3), map.get(MapConversions.YEARS));
        assertEquals(Integer.valueOf(0), map.get(MapConversions.MONTHS));
        assertEquals(Integer.valueOf(1), map.get(MapConversions.DAYS));
    }
}
