package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_STest {

    @Test
    public void testHigherEntry() {
        // Set up a simple ordered map
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");

        // Wrap it with the null‑safe implementation
        // Explicit type arguments are required because the class does not support inference in this context
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // 1) Normal case – key is between existing entries
        Entry<Integer, String> entry = safe.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", entry);
        assertEquals("higherEntry(2) should have key 3", Integer.valueOf(3), entry.getKey());
        assertEquals("higherEntry(2) should have value \"three\"", "three", entry.getValue());

        // 2) Edge case – key is the greatest entry; expect null
        assertNull("higherEntry(5) should be null because 5 is the highest key", safe.higherEntry(5));

        // 3) Null‑key handling – the implementation is null‑safe, so it should return null
        assertNull("higherEntry(null) should be null (null‑safe behavior)", safe.higherEntry(null));
    }
}
