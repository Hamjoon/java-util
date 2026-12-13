package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZoneIdConversions;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.Map;

/**
 * Tests for {@link ZoneIdConversions#toMap(Object, Converter)}.
 */
public class ZoneIdConversions_toMap_1_STest {

    @Test
    public void testToMap() {
        // Arrange: a known ZoneId and a mock Converter (the conversion logic does not use the converter)
        ZoneId zone = ZoneId.of("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Map<String, Object> result = ZoneIdConversions.toMap(zone, mockConverter);

        // Assert: result is a non‑null map, of the expected type, and contains the expected entry
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should be an instance of CompactMap", result instanceof CompactMap);
        // The current implementation stores the ZoneId under the key "zone"
        assertThat("Map should contain the ZoneId entry under key \"zone\"",
                result, Matchers.hasEntry("zone", zone));

        // The map should contain exactly one entry – this is the current contract of ZoneIdConversions
        assertEquals("Map should contain exactly one entry", 1, result.size());
    }
}
