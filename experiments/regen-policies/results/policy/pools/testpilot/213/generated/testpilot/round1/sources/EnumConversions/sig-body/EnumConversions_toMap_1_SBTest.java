package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link EnumConversions#toMap(Object, Converter)}.
 */
public class EnumConversions_toMap_1_SBTest {

    // Simple enum used for testing
    private enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testToMap() {
        // Arrange: create a mock Converter (not used by the method) and an enum instance
        Converter mockConverter = Mockito.mock(Converter.class);
        SampleEnum enumInstance = SampleEnum.ONE;

        // Act: invoke the method under test
        Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);

        // Assert: the map should contain exactly one entry with key "name" and the enum name as value
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain key 'name'", result.containsKey("name"));
        assertEquals("Value for key 'name' should be the enum name", enumInstance.name(), result.get("name"));
    }
}
