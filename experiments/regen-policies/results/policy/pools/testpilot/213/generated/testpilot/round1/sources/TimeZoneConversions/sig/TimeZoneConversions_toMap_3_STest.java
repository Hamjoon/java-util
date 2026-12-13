package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Map;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – a known TimeZone and a mock Converter
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the TimeZone to a Map
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);

        // Assert – the map is not null and contains the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertThat(result.keySet(), hasItems("id", "rawOffset", "useDaylightTime"));

        // Verify the values match the original TimeZone
        assertEquals("TimeZone id must be mapped correctly", tz.getID(), result.get("id"));
        assertEquals("Raw offset must be mapped correctly", tz.getRawOffset(), result.get("rawOffset"));
        assertEquals("useDaylightTime flag must be mapped correctly", tz.useDaylightTime(), result.get("useDaylightTime"));

        // The Converter should not be invoked for simple scalar fields
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
