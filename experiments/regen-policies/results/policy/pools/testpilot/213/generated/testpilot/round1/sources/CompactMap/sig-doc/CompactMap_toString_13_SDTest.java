package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_13_SDTest {

    @Test
    public void testToString() {
        // empty map should render as "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // map with several entries, including null key and null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 3);
        map.put("c", null);

        // CompactMap preserves insertion order, so the string representation must match exactly
        String expected = "{a=1, b=2, null=3, c=null}";
        assertEquals(expected, map.toString());

        // after removing an entry the string must reflect the new content
        map.remove("b");
        String afterRemoval = "{a=1, null=3, c=null}";
        assertEquals(afterRemoval, map.toString());
    }
}
