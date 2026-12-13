package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SBTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Act & Assert: lowerEntry should return the entry whose key is the greatest key
        // strictly less than the supplied key.
        Map.Entry<String, Integer> lowerB = map.lowerEntry("b");
        assertNotNull("lowerEntry(\"b\") should not be null", lowerB);
        assertEquals("Key of lowerEntry(\"b\") should be \"a\"", "a", lowerB.getKey());
        assertEquals("Value of lowerEntry(\"b\") should be 1", Integer.valueOf(1), lowerB.getValue());

        // The smallest key has no lower entry.
        assertNull("lowerEntry(\"a\") should be null because there is no smaller key", map.lowerEntry("a"));

        // Null keys are supported; they are treated as the smallest possible key,
        // therefore there is no entry lower than null.
        assertNull("lowerEntry(null) should be null because null is the smallest key", map.lowerEntry(null));
    }
}
