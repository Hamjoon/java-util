package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class MapConversions_toStringBuffer_12_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a map with a few entries
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("alpha", 123);
        map.put("beta", "xyz");
        map.put("gamma", true);

        // Act – convert the map to a StringBuffer using the method under test
        StringBuffer sb = MapConversions.toStringBuffer(map, null);

        // Assert – the result must be a non‑null StringBuffer
        assertNotNull("The returned StringBuffer should not be null", sb);

        // The StringBuffer's content should be the same as the map's standard toString()
        // representation (order is preserved by CompactLinkedMap)
        String expected = map.toString();   // e.g. {alpha=123, beta=xyz, gamma=true}
        assertEquals("StringBuffer content should match map's toString()", expected, sb.toString());
    }
}
