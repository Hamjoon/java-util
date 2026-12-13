package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link ZoneOffsetConversions#toMap(Object, Converter)}.
 */
public class ZoneOffsetConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a ZoneOffset instance and a dummy Converter (not used by the method)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30); // +05:30
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ZoneOffset to a Map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, mockConverter);

        // Assert – the map contains the expected keys/values
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Expected values derived from the ZoneOffset API
        String expectedId = offset.getId();                 // "+05:30"
        Integer expectedTotalSeconds = offset.getTotalSeconds(); // 19800

        // The implementation of ZoneOffsetConversions uses the key "offsetId" for the ID.
        assertEquals("Map should contain the correct 'offsetId' entry",
                expectedId, result.get("offsetId"));
        assertEquals("Map should contain the correct 'totalSeconds' entry",
                expectedTotalSeconds, result.get("totalSeconds"));
    }
}
