package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Period instance and a mock Converter (not used by the method)
        Period period = Period.of(1, 2, 3); // ISO‑8601 string will be "P1Y2M3D"
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = PeriodConversions.toMap(period, mockConverter);

        // Assert: result is a non‑null map with exactly one entry
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly one entry", 1, result.size());

        // The key used by PeriodConversions is expected to be "period"
        String expectedKey = "period";

        // Verify that the map contains the expected key and value
        assertTrue("Result map should contain the key 'period'", result.containsKey(expectedKey));
        assertEquals("The value should be the ISO‑8601 string representation of the Period",
                period.toString(), result.get(expectedKey));
    }
}
