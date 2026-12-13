package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearMonthConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import java.time.YearMonth;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class YearMonthConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a YearMonth instance and a mock Converter (not used by the method)
        YearMonth yearMonth = YearMonth.of(2021, 12);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toMap method
        Map result = YearMonthConversions.toMap(yearMonth, mockConverter);

        // Assert: verify the map contents and type
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be a CompactLinkedMap",
                result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly two entries", 2, result.size());
        assertEquals("Year entry should match the YearMonth year", 2021, result.get("year"));
        assertEquals("Month entry should match the YearMonth month value", 12, result.get("month"));

        // Verify that the converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
