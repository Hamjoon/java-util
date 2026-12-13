package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.MonthDay;
import java.util.Map;
import static org.junit.Assert.*;

public class MonthDayConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a MonthDay instance to be converted
        MonthDay monthDay = MonthDay.of(12, 31);

        // Act – invoke the static conversion method (converter is not needed for this conversion)
        Map<?, ?> result = MonthDayConversions.toMap(monthDay, null);

        // Assert – the result must be a CompactLinkedMap containing the expected entries
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Month value should be 12", 12, result.get("month"));
        assertEquals("Day value should be 31", 31, result.get("day"));
    }
}
