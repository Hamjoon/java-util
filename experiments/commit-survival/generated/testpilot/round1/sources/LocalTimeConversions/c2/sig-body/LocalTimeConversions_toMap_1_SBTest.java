package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Map;

public class LocalTimeConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a LocalTime instance and a mock Converter (which should not be used)
        LocalTime time = LocalTime.of(13, 45, 30);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, mockConverter);

        // Assert: result is a non‑null map containing exactly one entry with the correct key/value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertThat("Map should contain the TIME entry with the correct string value",
                result, Matchers.hasEntry(MapConversions.TIME, time.toString()));

        // Verify: the converter was not interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
