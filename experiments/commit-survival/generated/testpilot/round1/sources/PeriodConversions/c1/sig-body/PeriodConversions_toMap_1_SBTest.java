package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;

public class PeriodConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Period with known values
        Period period = Period.of(5, 7, 12); // 5 years, 7 months, 12 days

        // Act: invoke the static toMap method (converter is not used, pass null)
        Map<String, Object> result = PeriodConversions.toMap(period, null);

        // Assert: result should be a CompactLinkedMap containing the correct entries
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be an instance of CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly three entries", 3, result.size());

        // Verify each key/value pair
        assertEquals("Years value mismatch", 5, result.get(MapConversions.YEARS));
        assertEquals("Months value mismatch", 7, result.get(MapConversions.MONTHS));
        assertEquals("Days value mismatch", 12, result.get(MapConversions.DAYS));
    }
}
