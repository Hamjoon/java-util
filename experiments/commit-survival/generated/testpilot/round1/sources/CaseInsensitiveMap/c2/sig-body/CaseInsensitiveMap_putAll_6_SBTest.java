package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code putAll} method of {@link CaseInsensitiveMap}.
 * The test verifies that:
 * <ul>
 *   <li>Entries from a regular {@link Map} are added correctly.</li>
 *   <li>Key lookup is case‑insensitive after the operation.</li>
 *   <li>Adding entries from another {@code CaseInsensitiveMap} (which yields {@code CaseInsensitiveEntry}
 *       objects) works as expected.</li>
 *   <li>The map size reflects the total number of distinct keys.</li>
 * </ul>
 */
public class CaseInsensitiveMap_putAll_6_SBTest {

    @Test
    public void testPutAll() {
        // -----------------------------------------------------------------
        // 1. Initialise a CaseInsensitiveMap with a single entry.
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, String> target = new CaseInsensitiveMap<>();
        target.put("One", "1");               // original case "One"

        // -----------------------------------------------------------------
        // 2. Prepare a regular HashMap with mixed‑case keys.
        // -----------------------------------------------------------------
        Map<String, String> source = new HashMap<>();
        source.put("TWO", "2");                // upper case key
        source.put("three", "3");              // lower case key

        // -----------------------------------------------------------------
        // 3. Use putAll to merge the regular map into the target.
        // -----------------------------------------------------------------
        target.putAll(source);

        // -----------------------------------------------------------------
        // 4. Verify that all entries are present and that look‑ups are
        //    case‑insensitive.
        // -----------------------------------------------------------------
        assertEquals("Map should contain three distinct keys", 3, target.size());

        // Direct key (original case) look‑ups
        assertEquals("1", target.get("One"));
        assertEquals("2", target.get("TWO"));
        assertEquals("3", target.get("three"));

        // Case‑insensitive look‑ups
        assertEquals("1", target.get("one"));
        assertEquals("2", target.get("two"));
        assertEquals("3", target.get("THREE"));

        // -----------------------------------------------------------------
        // 5. Now add entries from another CaseInsensitiveMap (which will
        //    provide CaseInsensitiveEntry objects internally).
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, String> another = new CaseInsensitiveMap<>();
        another.put("Four", "4");
        another.put("FIVE", "5");

        target.putAll(another);

        // -----------------------------------------------------------------
        // 6. Verify the new entries are also present and case‑insensitive.
        // -----------------------------------------------------------------
        assertEquals("Map should now contain five distinct keys", 5, target.size());
        assertEquals("4", target.get("four"));
        assertEquals("5", target.get("five"));
        assertEquals("4", target.get("Four"));
        assertEquals("5", target.get("FIVE"));
    }
}
