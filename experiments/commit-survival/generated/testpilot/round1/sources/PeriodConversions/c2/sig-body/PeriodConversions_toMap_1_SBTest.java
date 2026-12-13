package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Period and a dummy Converter (not used by the method)
        Period period = Period.of(5, 7, 12);
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = PeriodConversions.toMap(period, dummyConverter);

        // Assert: result is a CompactLinkedMap with the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        assertEquals("Map should contain exactly three entries", 3, result.size());
        assertEquals("Years entry should match the period's years", 5, result.get(MapConversions.YEARS));
        assertEquals("Months entry should match the period's months", 7, result.get(MapConversions.MONTHS));
        assertEquals("Days entry should match the period's days", 12, result.get(MapConversions.DAYS));
    }
}
