package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map.Entry;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBTest {

    @Test
    public void testHigherEntry() {
        // Create a null‑safe navigable map and populate it with ordered keys
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // higherEntry should return the entry whose key is strictly greater than the supplied key
        Entry<String, Integer> higher = map.higherEntry("a");
        assertNotNull("higherEntry(\"a\") should not be null", higher);
        assertEquals("higherEntry(\"a\") should have key \"b\"", "b", higher.getKey());
        assertEquals("higherEntry(\"a\") should have value 2", Integer.valueOf(2), higher.getValue());

        // When there is no higher key, higherEntry must return null
        Entry<String, Integer> none = map.higherEntry("c");
        assertNull("higherEntry(\"c\") should be null because there is no greater key", none);
    }
}
