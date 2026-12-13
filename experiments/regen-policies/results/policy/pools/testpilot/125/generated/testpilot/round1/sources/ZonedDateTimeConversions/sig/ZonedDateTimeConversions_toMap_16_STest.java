package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * Tests for {@link ZonedDateTimeConversions#toMap(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 15,               // year, month, day
                13, 45, 30, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("America/New_York") // zone (which includes offset)
        );

        // A mock Converter that simply returns the supplied value unchanged.
        // This mirrors the default behaviour of the real Converter for primitive values.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = ZonedDateTimeConversions.toMap(zdt, mockConverter);

        // Assert – the result is a non‑null map containing the expected entries
        assertNotNull("Resulting map must not be null", result);
        // The implementation returns a CompactMap; verify the concrete type as well
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Verify each expected key/value pair
        assertThat(result, Matchers.hasEntry("year", 2023));
        assertThat(result, Matchers.hasEntry("month", 5));
        assertThat(result, Matchers.hasEntry("day", 15));
        assertThat(result, Matchers.hasEntry("hour", 13));
        assertThat(result, Matchers.hasEntry("minute", 45));
        assertThat(result, Matchers.hasEntry("second", 30));
        assertThat(result, Matchers.hasEntry("nano", 123_456_789));

        // Offset is expressed as a string like "-04:00" for New York in May (EDT)
        String expectedOffset = zdt.getOffset().toString(); // e.g., "-04:00"
        assertThat(result, Matchers.hasEntry("offset", expectedOffset));

        // Zone identifier should be the same as the original ZoneId
        String expectedZone = zdt.getZone().toString(); // e.g., "America/New_York"
        assertThat(result, Matchers.hasEntry("zone", expectedZone));

        // No unexpected keys should be present
        assertEquals("Map should contain exactly 9 entries", 9, result.size());
    }
}
