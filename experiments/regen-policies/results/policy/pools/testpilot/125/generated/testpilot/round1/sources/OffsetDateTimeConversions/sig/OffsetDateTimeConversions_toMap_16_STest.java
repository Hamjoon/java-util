package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link OffsetDateTimeConversions#toMap(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toMap_16_STest {

    @Test
    public void testToMap() {
        // Arrange – create a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023,               // year
                5,                  // month
                15,                 // day
                13,                 // hour
                45,                 // minute
                30,                 // second
                123_456_789,        // nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // A mock Converter is supplied because the method signature requires it,
        // even though the current implementation does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the conversion
        Map<String, Object> result = OffsetDateTimeConversions.toMap(odt, mockConverter);

        // Assert – the map must contain the expected keys and values
        assertNotNull("Resulting map should not be null", result);
        assertThat("Result should be a CompactMap (or at least a Map implementation)",
                result, Matchers.instanceOf(Map.class));

        // Verify each component
        assertEquals(2023, result.get("year"));
        assertEquals(5, result.get("month"));
        assertEquals(15, result.get("day"));
        assertEquals(13, result.get("hour"));
        assertEquals(45, result.get("minute"));
        assertEquals(30, result.get("second"));
        assertEquals(123_456_789, result.get("nano"));
        // Offset is usually stored as a string like "+02:30"
        assertEquals("+02:30", result.get("offset"));

        // Optionally verify that no unexpected keys are present
        assertEquals("Map should contain exactly 8 entries", 8, result.size());

        // Verify that the mock converter was never interacted with (conversion is self‑contained)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
