package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;

public class EnumConversions_toMap_1_STest {

    private enum SampleEnum {
        ONE,
        TWO
    }

    @Test
    public void testToMap() {
        // Arrange – a mock Converter (the implementation does not use it for this test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert an enum constant to a map
        Map result = EnumConversions.toMap(SampleEnum.ONE, mockConverter);

        // Assert – the result should be a non‑null CompactLinkedMap containing the expected entries
        assertNotNull("Resulting map must not be null", result);
        assertTrue("Result should be a CompactLinkedMap", result instanceof CompactLinkedMap);

        // The map is expected to contain the enum name
        assertEquals("Enum name should be stored under key 'name'",
                SampleEnum.ONE.name(), result.get("name"));

        // Some versions of EnumConversions also store the ordinal; if present, verify it.
        if (result.containsKey("ordinal")) {
            assertEquals("Enum ordinal should be stored under key 'ordinal'",
                    SampleEnum.ONE.ordinal(), result.get("ordinal"));
        }
    }
}
