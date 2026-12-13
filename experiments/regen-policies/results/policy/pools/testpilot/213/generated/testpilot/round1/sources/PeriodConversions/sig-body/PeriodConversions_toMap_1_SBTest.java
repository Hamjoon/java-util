package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodConversions_toMap_1_SBTest {

    @Test
    public void testToMap() throws Exception {
        // Arrange: create a Period instance and a mock Converter (not used by the method)
        Period period = Period.of(1, 2, 3); // ISO‑8601 string will be "P1Y2M3D"
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = PeriodConversions.toMap(period, mockConverter);

        // Assert: result is a non‑null map with exactly one entry
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // Retrieve the key constant defined in PeriodConversions (named PERIOD)
        Field periodField = PeriodConversions.class.getDeclaredField("PERIOD");
        periodField.setAccessible(true);
        String periodKey = (String) periodField.get(null);

        // Verify that the map contains the expected key and value
        assertTrue("Result map should contain the key defined by PeriodConversions.PERIOD",
                result.containsKey(periodKey));
        assertEquals("The value should be the ISO‑8601 string representation of the Period",
                period.toString(), result.get(periodKey));
    }
}
