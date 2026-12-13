package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CaseInsensitiveMap_copy_5_STest {

    @Test
    public void testCopy() {
        // Prepare source map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        source.put("One", 1);
        source.put("TWO", 2);

        // Prepare destination map that already contains a conflicting key (different case)
        CaseInsensitiveMap<String, Integer> dest = new CaseInsensitiveMap<>();
        dest.put("ONE", 99);   // should be overwritten by source entry "One"
        dest.put("three", 3);  // should remain untouched after copy

        // Use a fresh CaseInsensitiveMap instance to invoke the protected copy method
        CaseInsensitiveMap<String, Integer> helper = new CaseInsensitiveMap<>();
        Map<String, Integer> result = helper.copy(source, dest);

        // The method should return the destination map itself
        assertSame("copy should return the destination map", dest, result);

        // Destination should now contain the source entries (overwriting case‑insensitively)
        // plus any original entries that did not clash.
        int expectedSize = source.size() + 1; // the "three" entry remains
        assertEquals("Destination size should match source size plus non‑conflicting entries",
                     expectedSize, dest.size());

        // Verify source entries are present (case‑insensitively)
        assertEquals("Key 'one' should map to 1 after copy", Integer.valueOf(1), dest.get("one"));
        assertEquals("Key 'Two' should map to 2 after copy", Integer.valueOf(2), dest.get("Two"));

        // The original entry with key "ONE" must have been overwritten by source entry "One"
        assertEquals("Overwritten key should reflect source value", Integer.valueOf(1), dest.get("ONE"));

        // The entry that did not clash with source must still be present
        assertEquals("Unrelated entry must remain unchanged", Integer.valueOf(3), dest.get("three"));

        // Modifying source after copy must not affect destination (deep copy of mappings)
        source.put("Three", 3);
        assertNull("Destination must not contain newly added source key", dest.get("Three"));
    }
}
