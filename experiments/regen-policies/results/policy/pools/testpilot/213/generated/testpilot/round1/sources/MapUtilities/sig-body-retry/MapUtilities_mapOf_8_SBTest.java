package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Iterator;
import java.lang.reflect.Field;

public class MapUtilities_mapOf_8_SBTest {

    @Test
    public void testMapOf() {
        // 1. null argument -> empty unmodifiable map
        @SuppressWarnings("unchecked")
        Map<Object, Object> nullMap = (Map<Object, Object>) MapUtilities.mapOf((Object[]) null);
        assertTrue("Map should be empty when null is passed", nullMap.isEmpty());
        try {
            nullMap.put("x", "y");
            fail("Expected UnsupportedOperationException for modifying unmodifiable map");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. empty varargs -> empty unmodifiable map
        Map<?, ?> emptyMap = MapUtilities.mapOf();
        assertTrue("Map should be empty when no arguments are passed", emptyMap.isEmpty());

        // 3. normal usage -> correct size, values and insertion order
        Map<String, Integer> normalMap = MapUtilities.mapOf("a", 1, "b", 2);
        assertEquals("Map should contain 2 entries", 2, normalMap.size());
        assertEquals(Integer.valueOf(1), normalMap.get("a"));
        assertEquals(Integer.valueOf(2), normalMap.get("b"));

        Iterator<Map.Entry<String, Integer>> it = normalMap.entrySet().iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next().getKey());
        assertTrue(it.hasNext());
        assertEquals("b", it.next().getKey());
        assertFalse(it.hasNext());

        // 4. odd number of arguments -> IllegalArgumentException
        try {
            MapUtilities.mapOf("onlyKey");
            fail("Expected IllegalArgumentException for odd number of arguments");
        } catch (IllegalArgumentException ignored) {
        }

        // 5. too many entries -> IllegalArgumentException
        try {
            Field maxField = MapUtilities.class.getDeclaredField("MAX_ENTRIES");
            maxField.setAccessible(true);
            int maxEntries = (int) maxField.get(null);
            int tooMany = maxEntries + 1; // exceed the limit
            Object[] many = new Object[tooMany * 2];
            for (int i = 0; i < many.length; i++) {
                many[i] = i; // simple distinct keys/values
            }
            MapUtilities.mapOf(many);
            fail("Expected IllegalArgumentException for exceeding MAX_ENTRIES");
        } catch (IllegalArgumentException ignored) {
        } catch (Exception e) {
            fail("Unexpected exception while testing max entries: " + e);
        }
    }
}
