package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.util.Map;
import org.mockito.Mockito;

public class LocalTimeConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(13, 45, 30);
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, converter);

        // Assert: verify the map contents
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the LOCAL_TIME key",
                result.containsKey(MapConversions.LOCAL_TIME));
        assertEquals("Value should be the string representation of the LocalTime",
                time.toString(),
                result.get(MapConversions.LOCAL_TIME));
    }
}
