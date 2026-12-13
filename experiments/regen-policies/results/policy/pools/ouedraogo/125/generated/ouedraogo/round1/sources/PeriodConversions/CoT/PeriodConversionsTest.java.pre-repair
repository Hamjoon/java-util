package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Period;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class PeriodConversionsTest {

    /** Helper to retrieve the key names from MapConversions via reflection. */
    private static String getKey(String fieldName) throws Exception {
        Class<?> mc = Class.forName("com.cedarsoftware.util.convert.MapConversions");
        Field f = mc.getField(fieldName);
        return (String) f.get(null);
    }

    @Test
    public void testToMapBasicFunctionality() throws Exception {
        // Arrange
        Period period = Period.of(5, 3, 12); // 5 years, 3 months, 12 days
        // Converter is not used by the method, so we can safely pass null
        Object from = period;

        // Act
        Map<String, Object> result = PeriodConversions.toMap(from, null);

        // Assert
        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // Retrieve the expected keys via reflection
        String yearsKey = getKey("YEARS");
        String monthsKey = getKey("MONTHS");
        String daysKey = getKey("DAYS");

        assertEquals("Years value must match", period.getYears(), result.get(yearsKey));
        assertEquals("Months value must match", period.getMonths(), result.get(monthsKey));
        assertEquals("Days value must match", period.getDays(), result.get(daysKey));

        // Verify insertion order (CompactMap preserves insertion order when built with builder().insertionOrder())
        // The iterator of entrySet should return entries in the order we inserted them.
        String[] expectedOrder = new String[]{yearsKey, monthsKey, daysKey};
        int idx = 0;
        for (Map.Entry<String, Object> entry : result.entrySet()) {
            assertEquals("Key order must be preserved", expectedOrder[idx], entry.getKey());
            idx++;
        }
    }

    @Test
    public void testToMapWithNullConverter() throws Exception {
        // Arrange
        Period period = Period.of(0, 0, 0);
        // Act
        Map<String, Object> result = PeriodConversions.toMap(period, null);
        // Assert – same assertions as basic test but values are zero
        assertNotNull(result);
        assertEquals(3, result.size());

        String yearsKey = getKey("YEARS");
        String monthsKey = getKey("MONTHS");
        String daysKey = getKey("DAYS");

        assertEquals(Integer.valueOf(0), result.get(yearsKey));
        assertEquals(Integer.valueOf(0), result.get(monthsKey));
        assertEquals(Integer.valueOf(0), result.get(daysKey));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullFromThrowsNPE() {
        // Arrange
        Object from = null;
        // Act – should throw NullPointerException when trying to call period.getYears()
        PeriodConversions.toMap(from, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapInvalidTypeThrowsClassCastException() {
        // Arrange
        Object from = "I am not a Period";
        // Act – casting to Period will fail
        PeriodConversions.toMap(from, null);
    }

    @Test
    public void testToMapWithNegativePeriodValues() throws Exception {
        // Arrange
        Period period = Period.of(-2, -5, -10);
        // Act
        Map<String, Object> result = PeriodConversions.toMap(period, null);
        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());

        String yearsKey = getKey("YEARS");
        String monthsKey = getKey("MONTHS");
        String daysKey = getKey("DAYS");

        assertEquals(Integer.valueOf(-2), result.get(yearsKey));
        assertEquals(Integer.valueOf(-5), result.get(monthsKey));
        assertEquals(Integer.valueOf(-10), result.get(daysKey));
    }

    @Test
    public void testToMapResultIsCompactMapInstance() throws Exception {
        // Arrange
        Period period = Period.of(1, 1, 1);
        // Act
        Map<String, Object> result = PeriodConversions.toMap(period, null);
        // Assert – the concrete class should be CompactMap (or a subclass produced by the builder)
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);
    }

    @Test
    public void testToMapDoesNotModifyOriginalPeriod() throws Exception {
        // Arrange
        Period original = Period.of(3, 4, 5);
        Period copy = Period.of(original.getYears(), original.getMonths(), original.getDays());
        // Act
        PeriodConversions.toMap(original, null);
        // Assert – Period is immutable; ensure values unchanged
        assertEquals(copy, original);
    }
}
