package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_containsKey_7_SDTest {

    @Test
    public void testContainsKey() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("FirstKey", 1);
        map.put("secondKey", 2);
        map.put("THIRDKEY", 3);

        // Act & Assert: the same key in the original case must be found
        assertTrue("Exact case should be found", map.containsKey("FirstKey"));
        assertTrue("Exact case should be found", map.containsKey("secondKey"));
        assertTrue("Exact case should be found", map.containsKey("THIRDKEY"));

        // Act & Assert: different capitalisations must also be found
        assertTrue("Different case should be found", map.containsKey("firstkey"));
        assertTrue("Different case should be found", map.containsKey("FIRSTKEY"));
        assertTrue("Different case should be found", map.containsKey("SecondKey"));
        assertTrue("Different case should be found", map.containsKey("thirdkey"));
        assertTrue("Different case should be found", map.containsKey("ThirdKey"));

        // Act & Assert: a key that was never added must not be reported as present
        assertFalse("Missing key should not be found", map.containsKey("nonexistent"));
        assertFalse("Missing key with different case should not be found", map.containsKey("NoNeXiStEnT"));

        // Act & Assert: null is not a valid key for this map (should return false)
        assertFalse("Null key should not be found", map.containsKey(null));

        // Act & Assert: a non‑String key should be treated as absent
        Object nonStringKey = new Object();
        assertFalse("Non‑String key should not be found", map.containsKey(nonStringKey));

        // Additional verification using Hamcrest for readability
        assertThat("containsKey should be true for case‑insensitive match",
                map.containsKey("fIrStKeY"), is(true));
        assertThat("containsKey should be false for unknown key",
                map.containsKey("unknown"), is(false));
    }
}
