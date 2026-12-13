package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LocalTimeConversions_toMap_1_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a LocalTime instance and a mock Converter (not used by the method)
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = LocalTimeConversions.toMap(time, mockConverter);

        // Assert: result should be a CompactLinkedMap containing the correct entry
        assertNotNull("Result map should not be null", result);
        assertTrue("Result map should be instance of CompactLinkedMap",
                result instanceof CompactLinkedMap);

        // The map should contain exactly one entry
        assertThat(result.entrySet(), hasSize(1));

        // Verify the key and value
        assertTrue("Map should contain the TIME key", result.containsKey(MapConversions.TIME));
        Object value = result.get(MapConversions.TIME);
        assertNotNull("Value for TIME key should not be null", value);
        assertEquals("Value should be the string representation of the LocalTime",
                time.toString(), value);
    }
}
