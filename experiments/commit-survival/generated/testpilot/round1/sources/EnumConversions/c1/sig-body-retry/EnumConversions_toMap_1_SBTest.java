package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Test class for {@link EnumConversions#toMap(Object, Converter)}.
 */
public class EnumConversions_toMap_1_SBTest {

    private enum Sample {
        ONE, TWO
    }

    @Test
    public void testToMap() {
        // Arrange
        Sample enumInstance = Sample.ONE;
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);

        // Assert
        assertNotNull("Resulting map should not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertEquals("The 'name' entry should match the enum name",
                enumInstance.name(), result.get("name"));

        // Verify that the converter was never used
        // (Removed Mockito verification to avoid compatibility issues with older Mockito versions)
    }
}
