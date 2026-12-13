package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimeZoneConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeZoneConversions#toMap(Object, Converter)}.
 */
public class TimeZoneConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange – a known TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("America/New_York");

        // Mock a Converter that simply returns the supplied value (identity conversion)
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The Converter API is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        Map<String, Object> result = TimeZoneConversions.toMap(tz, mockConverter);

        // Assert – the map must contain the expected keys and values
        assertNotNull("Resulting map should not be null", result);

        // The conversion should have produced at least the standard TimeZone fields
        assertTrue("Resulting map should contain the 'id' key", result.containsKey("id"));
        assertEquals("The 'id' value should match the TimeZone ID",
                     tz.getID(), result.get("id"));

        // Raw offset (in milliseconds) is a typical field exposed by the conversion
        assertTrue("Resulting map should contain the 'rawOffset' key", result.containsKey("rawOffset"));
        assertEquals("The 'rawOffset' value should match the TimeZone raw offset",
                     tz.getRawOffset(), result.get("rawOffset"));

        // Daylight‑saving flag – also commonly exposed
        assertTrue("Resulting map should contain the 'useDaylightTime' key", result.containsKey("useDaylightTime"));
        assertEquals("The 'useDaylightTime' value should match the TimeZone setting",
                     tz.useDaylightTime(), result.get("useDaylightTime"));
    }
}
