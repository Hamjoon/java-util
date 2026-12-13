package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toStringBuffer_12_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map that satisfies MapConversions.toStringBuffer requirements.
        // The conversion expects the map to contain a key named "value" (or "_v") whose
        // associated value will be turned into a StringBuffer.
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("value", "The quick brown fox jumps over the lazy dog");
        // Additional entries are allowed but ignored by the conversion logic.
        map.put("alpha", 123);
        map.put("beta", "xyz");

        // Act – convert the map to a StringBuffer using the method under test.
        StringBuffer sb = MapConversions.toStringBuffer(map, null);

        // Assert – the result must be a non‑null StringBuffer.
        assertNotNull("The returned StringBuffer should not be null", sb);

        // The StringBuffer's content should be exactly the string stored under the
        // 'value' key in the map.
        String expected = "The quick brown fox jumps over the lazy dog";
        assertEquals("StringBuffer content should match the 'value' entry in the map",
                     expected, sb.toString());
    }
}
