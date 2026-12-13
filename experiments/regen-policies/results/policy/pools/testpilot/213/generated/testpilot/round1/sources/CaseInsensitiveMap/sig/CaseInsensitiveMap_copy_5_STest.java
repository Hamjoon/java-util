package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_copy_5_STest {

    @Test
    public void testCopy() {
        // Prepare source map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> source = new CaseInsensitiveMap<>();
        source.put("KeyOne", 1);
        source.put("keyTwo", 2);
        source.put("KEYThree", 3);

        // Prepare destination map that already contains a key that will be overwritten
        CaseInsensitiveMap<String, Integer> dest = new CaseInsensitiveMap<>();
        dest.put("keyone", 99);   // will be overwritten by source entry "KeyOne"
        dest.put("existing", 42); // should remain untouched

        // Invoke the protected copy method (accessible because test class is in the same package)
        dest.copy(source, dest);

        // Verify that all entries from source are present in dest (case‑insensitively)
        assertEquals("Destination map should contain exactly 4 entries after copy", 4, dest.size());

        // Overwritten entry
        assertEquals("Value for 'KeyOne' should be overwritten by source", Integer.valueOf(1), dest.get("KEYONE"));
        // New entries
        assertEquals(Integer.valueOf(2), dest.get("keytwo"));
        assertEquals(Integer.valueOf(3), dest.get("keythree"));
        // Existing entry that was not in source should stay unchanged
        assertEquals(Integer.valueOf(42), dest.get("EXISTING"));

        // Ensure source map remains unchanged
        assertEquals(Integer.valueOf(1), source.get("keyone"));
        assertEquals(Integer.valueOf(2), source.get("KEYTWO"));
        assertEquals(Integer.valueOf(3), source.get("keythree"));
    }
}
