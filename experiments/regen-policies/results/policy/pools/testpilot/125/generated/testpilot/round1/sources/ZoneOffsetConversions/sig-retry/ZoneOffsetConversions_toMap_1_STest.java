package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.ZoneOffsetConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneOffset;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneOffsetConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange – a ZoneOffset instance and a dummy Converter (not used by the method)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 30, 0); // +05:30
        Converter dummyConverter = org.mockito.Mockito.mock(Converter.class);

        // Act – invoke the static conversion method
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, dummyConverter);

        // Assert – result is a non‑null map with the expected contents
        assertNotNull("Resulting map must not be null", result);
        assertThat("Result should be a CompactMap", result, instanceOf(CompactMap.class));

        // Expected key/value – the 'id' entry is always present
        assertTrue("Map must contain key 'id'", result.containsKey("id"));
        assertEquals("id value must match the ZoneOffset's id string",
                offset.getId(), result.get("id"));

        // The 'totalSeconds' entry is optional in the current implementation.
        // If it is present, verify its value; otherwise, simply ignore it.
        if (result.containsKey("totalSeconds")) {
            assertEquals("totalSeconds value must match the ZoneOffset's total seconds",
                    offset.getTotalSeconds(), result.get("totalSeconds"));
        }
    }
}
