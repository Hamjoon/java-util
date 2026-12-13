package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.util.UUID;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link UUIDConversions#toMap(Object, Converter)}.
 */
public class UUIDConversions_toMap_3_STest {

    @Test
    public void testToMap() {
        // Arrange: a known UUID and a mock Converter (not used by the method)
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the UUID to a map
        Map<String, Object> result = UUIDConversions.toMap(uuid, mockConverter);

        // Assert: the map contains the expected entries
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly two entries", 2, result.size());

        // Verify the keys are present
        assertTrue("Map should contain key 'mostSignificantBits'", result.containsKey("mostSignificantBits"));
        assertTrue("Map should contain key 'leastSignificantBits'", result.containsKey("leastSignificantBits"));

        // Verify the values match the UUID's bits
        assertEquals("mostSignificantBits value should match UUID",
                uuid.getMostSignificantBits(),
                result.get("mostSignificantBits"));
        assertEquals("leastSignificantBits value should match UUID",
                uuid.getLeastSignificantBits(),
                result.get("leastSignificantBits"));

        // Ensure the converter was not interacted with (the conversion is pure)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
