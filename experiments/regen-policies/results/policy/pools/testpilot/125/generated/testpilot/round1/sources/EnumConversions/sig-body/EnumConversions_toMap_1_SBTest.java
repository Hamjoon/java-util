package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

public class EnumConversions_toMap_1_SBTest {

    private enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testToMap() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Map<String, Object> result = EnumConversions.toMap(SampleEnum.TWO, mockConverter);

        // Assert: result is a non‑null map containing only the enum name
        assertNotNull("Resulting map should not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map should contain the key 'name'", result.containsKey("name"));
        assertEquals("The value for 'name' should be the enum constant's name",
                "TWO", result.get("name"));

        // The implementation uses CompactMap; verify the concrete type
        assertTrue("Result should be an instance of CompactMap",
                result instanceof CompactMap);

        // Verify that the Converter argument was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}
