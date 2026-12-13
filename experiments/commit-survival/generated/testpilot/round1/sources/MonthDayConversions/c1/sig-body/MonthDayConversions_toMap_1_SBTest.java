package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MonthDayConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import java.time.MonthDay;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MonthDayConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a MonthDay instance and a mock Converter (not used by the method)
        MonthDay monthDay = MonthDay.of(12, 25); // month = 12, day = 25
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);

        // Assert: verify the map structure and contents
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify individual entries
        assertEquals("Day entry should match the MonthDay's day", 25, result.get("day"));
        assertEquals("Month entry should match the MonthDay's month", 12, result.get("month"));

        // Verify the value types are Integer
        assertThat("Day value should be an Integer", result.get("day"), Matchers.instanceOf(Integer.class));
        assertThat("Month value should be an Integer", result.get("month"), Matchers.instanceOf(Integer.class));
    }
}
