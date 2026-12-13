package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code size()} method of {@link CompactMap}.
 * The test covers all internal representations that {@code size()} handles:
 * <ul>
 *   <li>empty map</li>
 *   <li>single entry (default representation)</li>
 *   <li>array representation (compact form)</li>
 *   <li>standard {@code Map} representation</li>
 * </ul>
 */
public class CompactMap_size_1_SBTest {

    @Test
    public void testSize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Empty CompactMap – should report size 0
        // -----------------------------------------------------------------
        CompactMap<String, String> emptyMap = new CompactMap<>();
        assertEquals("Empty map should have size 0", 0, emptyMap.size());

        // -----------------------------------------------------------------
        // 2. Single entry – after a normal put the internal representation
        //    is the “single entry” case, size must be 1
        // -----------------------------------------------------------------
        CompactMap<String, String> single = new CompactMap<>();
        single.put("k1", "v1");
        assertEquals("Map with one entry should have size 1", 1, single.size());

        // -----------------------------------------------------------------
        // 3. Array (compact) representation – force the internal 'val' to an
        //    Object[] that holds key/value pairs. Size = length/2.
        // -----------------------------------------------------------------
        CompactMap<String, String> arrayRep = new CompactMap<>();
        setInternalVal(arrayRep, new Object[]{"a", "1", "b", "2", "c", "3"}); // 3 pairs
        assertEquals("Array representation with 3 pairs should have size 3", 3, arrayRep.size());

        // -----------------------------------------------------------------
        // 4. Map representation – force the internal 'val' to a regular Map.
        // -----------------------------------------------------------------
        CompactMap<String, String> mapRep = new CompactMap<>();
        Map<String, String> backing = new HashMap<>();
        backing.put("x", "10");
        backing.put("y", "20");
        backing.put("z", "30");
        setInternalVal(mapRep, backing);
        assertEquals("Map representation with 3 entries should have size 3", 3, mapRep.size());
    }

    /**
     * Utility that uses reflection to set the private {@code val} field of
     * {@link CompactMap}. The field name is taken directly from the source
     * snippet provided in the task description.
     *
     * @param map   the CompactMap instance whose internal value should be changed
     * @param value the new value for the {@code val} field
     * @throws Exception if reflection fails
     */
    private static void setInternalVal(CompactMap<?, ?> map, Object value) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        f.set(map, value);
    }
}
