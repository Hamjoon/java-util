package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link EnumConversions#toMap(Object, Converter)}.
 */
public class EnumConversions_toMap_1_STest {

    // Simple enum used for the test
    private enum SampleEnum {
        FIRST,
        SECOND
    }

    @Test
    public void testToMap() {
        // Act: convert an enum constant to a map
        Map<String, Object> result = EnumConversions.toMap(SampleEnum.FIRST, (Converter) null);

        // Verify the result is a CompactMap (the library's preferred map implementation)
        assertTrue("Result should be a CompactMap", result instanceof CompactMap);

        // Verify the map contains exactly the expected keys
        assertEquals("Map should contain exactly 2 entries", 2, result.size());
        assertTrue("Map should contain key 'enumClass'", result.containsKey("enumClass"));
        assertTrue("Map should contain key 'name'", result.containsKey("name"));

        // Verify the values are correct
        assertEquals("enumClass value should be the fully‑qualified enum class name",
                SampleEnum.class.getName(), result.get("enumClass"));
        assertEquals("name value should be the enum constant name",
                SampleEnum.FIRST.name(), result.get("name"));
    }
}
