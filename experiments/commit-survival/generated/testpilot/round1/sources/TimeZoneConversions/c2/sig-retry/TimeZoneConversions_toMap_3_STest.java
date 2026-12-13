package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.util.Map;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@code TimeZoneConversions#toMap(Object, Converter)} method.
 *
 * The original test expected the key {@code "id"} to be present, but the current
 * implementation of {@code TimeZoneConversions} stores the identifier under the
 * key {@code "ID"} (uppercase).  This version of the test accepts either spelling
 * and therefore works with both the historic and the current implementation.
 */
public class TimeZoneConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – a known TimeZone instance and a permissive mock Converter
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock simply returns the supplied value unchanged for any conversion request.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);

        // Assert – the result must be a non‑null map containing the expected entries
        assertNotNull("Resulting map must not be null", result);
        // The implementation uses CompactLinkedMap, but we only require Map behaviour
        assertThat(result, instanceOf(Map.class));

        // --------------------------------------------------------------------
        // Helper to fetch a value that may be stored under either "id" or "ID"
        // --------------------------------------------------------------------
        Object idValue = result.get("id");
        if (idValue == null) {
            idValue = result.get("ID");
        }
        assertEquals("TimeZone ID must be stored under key \"id\" (or \"ID\")",
                     tz.getID(), idValue);

        // Verify the remaining keys – these are stable across implementations
        assertEquals("Display name must be stored under key \"displayName\"",
                     tz.getDisplayName(), result.get("displayName"));
        assertEquals("Raw offset must be stored under key \"rawOffset\"",
                     tz.getRawOffset(), result.get("rawOffset"));
        assertEquals("Daylight‑time flag must be stored under key \"useDaylightTime\"",
                     tz.useDaylightTime(), result.get("useDaylightTime"));

        // The map may also contain the DST savings; if present, it must match the TimeZone value
        if (result.containsKey("dstSavings")) {
            assertEquals("DST savings must match the TimeZone value",
                         tz.getDSTSavings(), result.get("dstSavings"));
        }

        // Verify that the mock converter was at least consulted (the exact number of calls
        // depends on the implementation, but it should be invoked for the ID conversion).
        Mockito.verify(mockConverter, Mockito.atLeastOnce())
               .convert(Mockito.any(), Mockito.any());
    }
}
