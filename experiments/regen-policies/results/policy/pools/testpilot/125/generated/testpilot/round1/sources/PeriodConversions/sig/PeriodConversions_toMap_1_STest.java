package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.PeriodConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Period;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PeriodConversions#toMap(Object, Converter)}.
 */
public class PeriodConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a Period instance and a dummy Converter (not used by the implementation)
        Period period = Period.of(5, 6, 7);
        Converter converter = Mockito.mock(Converter.class);

        // Act: convert the Period to a Map
        Map<String, Object> map = PeriodConversions.toMap(period, converter);

        // Assert: the result is a non‑null CompactMap containing the expected entries
        assertNotNull("Resulting map should not be null", map);
        assertThat("Result should be a CompactMap", map, instanceOf(CompactMap.class));

        // Verify the map contains the correct keys and values
        assertThat(map, hasKey("years"));
        assertThat(map, hasKey("months"));
        assertThat(map, hasKey("days"));

        assertEquals("Years value should match the Period", 5, map.get("years"));
        assertEquals("Months value should match the Period", 6, map.get("months"));
        assertEquals("Days value should match the Period", 7, map.get("days"));
    }
}
