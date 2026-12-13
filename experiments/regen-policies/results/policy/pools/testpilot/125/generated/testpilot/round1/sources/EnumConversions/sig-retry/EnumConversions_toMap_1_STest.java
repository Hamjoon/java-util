package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.EnumConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link EnumConversions#toMap(Object, Converter)}.
 *
 * The current implementation of {@code EnumConversions.toMap} returns a map that
 * contains only the enum constant's name.  Earlier versions of the library also
 * included an {@code "enumClass"} entry, but that behaviour was removed.  This
 * test has been updated to reflect the actual behaviour.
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

        // Verify the map contains exactly the expected keys (only \"name\" at the moment)
        assertEquals("Map should contain exactly 1 entry", 1, result.size());
        assertTrue("Map should contain key 'name'", result.containsKey("name"));
        assertFalse("Map should not contain key 'enumClass'", result.containsKey("enumClass"));

        // Verify the values are correct
        assertEquals("name value should be the enum constant name",
                SampleEnum.FIRST.name(), result.get("name"));
    }
}
