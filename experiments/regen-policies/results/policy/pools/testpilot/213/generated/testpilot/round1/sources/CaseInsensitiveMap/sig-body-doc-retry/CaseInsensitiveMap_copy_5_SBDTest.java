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
        // 1. Copy from a regular Map – keys are copied with their original case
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
        // Keys retain the case they had in the source map
        assertEquals(Integer.valueOf(1), dest.get("One"));
        assertEquals(Integer.valueOf(2), dest.get("TWO"));
        assertEquals(Integer.valueOf(3), dest.get("three"));
        // Lower‑cased versions should not be present
        assertNull("lower‑cased key should not be present", dest.get("one"));
        assertNull("lower‑cased key should not be present", dest.get("two"));
        assertNull("lower‑cased key should not be present", dest.get("Three"));

        // ---------------------------------------------------------------
        // 2. Copy from another CaseInsensitiveMap – should use the fast path
        //    (keys are already stored in lower‑case)
        // ---------------------------------------------------------------
        CaseInsensitiveMap<String, Integer> sourceCIM = new CaseInsensitiveMap<>();
        sourceCIM.put("Alpha", 10);
        sourceCIM.put("BETA", 20);

        Map<String, Integer> dest2 = new HashMap<>();
        Map<String, Integer> result2 = map.copy(sourceCIM, dest2);

        assertSame("copy should return the destination map", dest2, result2);
        assertEquals(2, dest2.size());
        // Keys are normalized to lower‑case when copied from a CaseInsensitiveMap
        assertEquals(Integer.valueOf(10), dest2.get("alpha"));
        assertEquals(Integer.valueOf(20), dest2.get("beta"));
        // Original case keys should not be present
        assertNull(dest2.get("Alpha"));
        assertNull(dest2.get("BETA"));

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
