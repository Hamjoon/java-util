package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toMap(Object, Converter)}.
 */
public class UUIDConversions_toMap_3_SBTest {

    @Test
    public void testToMap() {
        // Arrange: create a UUID and a dummy Converter (not used by the method)
        UUID uuid = UUID.randomUUID();
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = UUIDConversions.toMap(uuid, dummyConverter);

        // Assert: the map should contain exactly one entry with the proper key and string value
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());

        // Verify the key is the constant defined in MapConversions
        assertTrue("Map should contain the UUID key",
                result.containsKey(MapConversions.UUID));

        // Verify the value is the UUID's string representation
        Object value = result.get(MapConversions.UUID);
        assertNotNull("Value for UUID key should not be null", value);
        assertTrue("Value should be a String", value instanceof String);
        assertEquals("String value should match uuid.toString()", uuid.toString(), value);

        // Optional: use Hamcrest for a more expressive assertion
        assertThat("Map entry should match expected key/value pair",
                result,
                Matchers.hasEntry(MapConversions.UUID, (Object) uuid.toString()));
    }
}
