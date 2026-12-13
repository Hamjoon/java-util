package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_replace_17_STest {

    @Test
    public void testReplace() {
        // Use the concrete implementation provided by the library
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Simple successful replace
        map.put("a", 1);
        boolean replaced = map.replace("a", 1, 2);
        assertTrue("replace should succeed when old value matches", replaced);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 2. Replace fails when old value does not match
        boolean notReplaced = map.replace("a", 1, 3);
        assertFalse("replace should fail when old value does not match", notReplaced);
        assertEquals(Integer.valueOf(2), map.get("a"));

        // 3. Replace fails when key is absent
        boolean absent = map.replace("b", null, 5);
        assertFalse("replace should fail for absent key", absent);
        assertNull("no entry should be created for absent key", map.get("b"));

        // 4. Replace works when the current value is null
        map.put("c", null);
        boolean nullOld = map.replace("c", null, 10);
        assertTrue("replace should succeed when old value is null and matches", nullOld);
        assertEquals(Integer.valueOf(10), map.get("c"));

        // 5. Replace works when the new value is null
        map.put("d", 4);
        boolean nullNew = map.replace("d", 4, null);
        assertTrue("replace should succeed when new value is null", nullNew);
        assertNull("value should be replaced with null", map.get("d"));
    }
}
