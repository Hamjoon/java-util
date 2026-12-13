package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CaseInsensitiveMap_copy_5_SBDTest {

    @Test
    public void testCopy() {
        // -----------------------------------------------------------------
        // 1. Copy from a regular Map – keys must be normalized (lower‑cased)
        // -----------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("TWO", 2);
        source.put("three", 3);

        Map<String, Integer> dest = new HashMap<>();
        Map<String, Integer> result = map.copy(source, dest);

        assertSame("copy should return the destination map", dest, result);
        assertEquals("dest should contain three entries", 3, dest.size());
        assertEquals(Integer.valueOf(1), dest.get("one"));
        assertEquals(Integer.valueOf(2), dest.get("two"));
        assertEquals(Integer.valueOf(3), dest.get("three"));
        assertNull("original case key should not be present", dest.get("One"));

        // ---------------------------------------------------------------
        // 2. Copy from another CaseInsensitiveMap – should use the fast path
        // ---------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> sourceCIM = new CaseInsensitiveMap<>();
        sourceCIM.put("Alpha", 10);
        sourceCIM.put("BETA", 20);

        Map<String, Integer> dest2 = new HashMap<>();
        Map<String, Integer> result2 = map.copy(sourceCIM, dest2);

        assertSame("copy should return the destination map", dest2, result2);
        assertEquals(2, dest2.size());
        assertEquals(Integer.valueOf(10), dest2.get("alpha"));
        assertEquals(Integer.valueOf(20), dest2.get("beta"));

        // ---------------------------------------------------------------
        // 3. Copy when source map is empty – destination must stay unchanged
        // ---------------------------------------------------------------
        Map<String, Integer> empty = new HashMap<>();
        Map<String, Integer> dest3 = new HashMap<>();
        dest3.put("existing", 99);

        Map<String, Integer> result3 = map.copy(empty, dest3);
        assertSame(dest3, result3);
        assertEquals(1, dest3.size());
        assertEquals(Integer.valueOf(99), dest3.get("existing"));
    }
}
