package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – a concrete TimeZone instance and a mock Converter (not used by the method)
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the TimeZone to a map
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);

        // Assert – the map is non‑null and contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertEquals("ID must match", tz.getID(), result.get("id"));
        assertEquals("Display name must match", tz.getDisplayName(), result.get("displayName"));
        assertEquals("Raw offset must match", tz.getRawOffset(), result.get("rawOffset"));
        assertEquals("useDaylightTime flag must match", tz.useDaylightTime(), result.get("useDaylightTime"));
        assertEquals("inDaylightTime flag must match", tz.inDaylightTime(new Date()), result.get("inDaylightTime"));

        // Some implementations also expose DST savings; verify if present
        if (result.containsKey("DSTSavings")) {
            assertEquals("DST savings must match", tz.getDSTSavings(), result.get("DSTSavings"));
        }

        // The method should not interact with the supplied Converter
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
