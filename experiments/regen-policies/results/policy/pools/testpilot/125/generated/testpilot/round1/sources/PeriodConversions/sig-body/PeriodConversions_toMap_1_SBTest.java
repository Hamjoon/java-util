package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class PeriodConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a Period and a mock Converter (the converter is not used by the method)
        Period period = Period.of(5, 3, 10); // 5 years, 3 months, 10 days
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = PeriodConversions.toMap(period, converter);

        // Assert: the map should contain the three expected entries with correct values
        assertEquals("Map should contain exactly three entries", 3, result.size());
        assertEquals("Years entry is incorrect", 5, result.get(MapConversions.YEARS));
        assertEquals("Months entry is incorrect", 3, result.get(MapConversions.MONTHS));
        assertEquals("Days entry is incorrect", 10, result.get(MapConversions.DAYS));

        // Assert: the returned map should be a CompactMap preserving insertion order
        assertTrue("Result should be an instance of CompactMap", result instanceof CompactMap);

        // Verify insertion order: years, months, days
        List<String> keysInOrder = new ArrayList<>(result.keySet());
        List<String> expectedOrder = Arrays.asList(
                MapConversions.YEARS,
                MapConversions.MONTHS,
                MapConversions.DAYS
        );
        assertEquals("Insertion order of keys is not as expected", expectedOrder, keysInOrder);
    }
}
