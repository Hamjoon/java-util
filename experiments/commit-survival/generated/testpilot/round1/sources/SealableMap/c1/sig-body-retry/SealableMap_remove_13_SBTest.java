package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableMap_remove_13_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("first", 10);
        map.put("second", 20);

        // Verify normal removal works when the map is not sealed
        Integer removedValue = map.remove("first");
        assertEquals(Integer.valueOf(10), removedValue);
        assertFalse("Key 'first' should have been removed", map.containsKey("first"));
        assertEquals("Map should contain only one entry after removal", 1, map.size());

        // Seal the map – use reflection in case the seal method is not public or does not exist
        try {
            Method sealMethod = map.getClass().getDeclaredMethod("seal");
            sealMethod.setAccessible(true);
            sealMethod.invoke(map);
        } catch (NoSuchMethodException nsme) {
            // Fallback: try to set a private 'sealed' field directly
            try {
                Field sealedField = map.getClass().getDeclaredField("sealed");
                sealedField.setAccessible(true);
                sealedField.setBoolean(map, true);
            } catch (Exception e) {
                fail("Unable to seal the map for the test: " + e);
            }
        }

        // Verify that removal now throws an IllegalStateException
        try {
            map.remove("second");
            fail("Expected IllegalStateException when removing from a sealed map");
        } catch (IllegalStateException expected) {
            // Expected – the map is sealed, so removal is prohibited
        }
    }
}
