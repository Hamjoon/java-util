package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests the {@code OffsetDateTimeConversions#toMap(Object, Converter)} method.
 */
public class OffsetDateTimeConversions_toMap_16_SBTest {

    @Test
    public void testToMap() {
        // Arrange – a known OffsetDateTime instance
        OffsetDateTime expectedOdt = OffsetDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 0,             // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // Mock a Converter that simply returns the expected OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(OffsetDateTime.class)))
               .thenReturn(expectedOdt);

        // Act – invoke the method under test
        Map<String, Object> result = OffsetDateTimeConversions.toMap(new Object(), mockConverter);

        // Assert – the map must contain the three expected entries with correct string values
        assertNotNull("Result map should not be null", result);
        assertEquals("Result map should contain exactly three entries", 3, result.size());

        assertThat(result, Matchers.hasEntry(MapConversions.DATE, "2023-05-15"));
        assertThat(result, Matchers.hasEntry(MapConversions.TIME, "13:45:30"));
        assertThat(result, Matchers.hasEntry(MapConversions.OFFSET, "+02:30"));
    }
}
