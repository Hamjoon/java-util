package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Period;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.PERIOD;
import static org.junit.Assert.*;

public class PeriodConversionsTest {

    /**
     * Verify that a normal positive Period is converted to a map with the correct
     * key (MapConversions.PERIOD) and the ISO‑8601 string representation as the value.
     */
    @Test
    public void toMap_positivePeriod_returnsCorrectMap() {
        Period period = Period.of(1, 2, 3); // P1Y2M3D
        Converter converter = new Converter(new ConverterOptions()); // converter is not used

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map must contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the key defined in MapConversions.PERIOD", result.containsKey(PERIOD));
        assertEquals("Value must be the ISO‑8601 string representation of the Period",
                period.toString(), result.get(PERIOD));
    }

    /**
     * Verify that a Period representing a negative amount is handled correctly.
     * Period.toString() formats negative values with a leading minus sign, e.g. "P-5D".
     */
    @Test
    public void toMap_negativePeriod_returnsCorrectMap() {
        Period period = Period.ofDays(-5); // P-5D
        // Pass null for the converter – the method does not dereference it.
        Map<String, Object> result = PeriodConversions.toMap(period, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(period.toString(), result.get(PERIOD));
    }

    /**
     * Verify that a zero Period (all fields zero) is converted to the string "P0D".
     */
    @Test
    public void toMap_zeroPeriod_returnsP0D() {
        Period period = Period.of(0, 0, 0); // P0D
        Converter converter = new Converter(new ConverterOptions());

        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        assertEquals("P0D", result.get(PERIOD));
    }

    /**
     * Verify that passing a null Period causes a NullPointerException
     * because the implementation calls period.toString().
     */
    @Test(expected = NullPointerException.class)
    public void toMap_nullPeriod_throwsNPE() {
        Period period = null;
        PeriodConversions.toMap(period, null);
    }

    /**
     * Verify that passing an object that is not a Period results in a ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void toMap_nonPeriodObject_throwsClassCastException() {
        String notAPeriod = "I am not a Period";
        PeriodConversions.toMap(notAPeriod, null);
    }

    /**
     * Verify that the returned map is mutable – callers can add additional entries.
     */
    @Test
    public void toMap_returnedMapIsMutable() {
        Period period = Period.ofMonths(7);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        // Mutate the map
        map.put("extraKey", "extraValue");

        assertEquals(2, map.size());
        assertEquals("extraValue", map.get("extraKey"));
    }

    /**
     * Verify that the map preserves insertion order (LinkedHashMap behavior).
     * Although PeriodConversions only inserts a single entry, this test ensures the
     * concrete implementation is a LinkedHashMap by checking the class type.
     */
    @Test
    public void toMap_returnsLinkedHashMap() {
        Period period = Period.ofYears(2);
        Map<String, Object> map = PeriodConversions.toMap(period, null);

        assertTrue("Returned map should be an instance of LinkedHashMap",
                map.getClass().getName().contains("LinkedHashMap"));
    }
}
