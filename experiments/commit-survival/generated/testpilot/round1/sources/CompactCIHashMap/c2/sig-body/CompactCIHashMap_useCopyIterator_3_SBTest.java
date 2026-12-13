package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_useCopyIterator_3_SBTest {

    // Subclass to expose the protected method
    private static class TestMap extends CompactCIHashMap {
        boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        // Verify the default (empty) map
        TestMap emptyMap = new TestMap();
        assertFalse("useCopyIterator() should return false for an empty map", emptyMap.callUseCopyIterator());

        // Verify after adding entries
        emptyMap.put("One", 1);
        emptyMap.put("Two", 2);
        assertFalse("useCopyIterator() should return false after adding entries", emptyMap.callUseCopyIterator());

        // Verify via reflection (covers the protected visibility directly)
        try {
            java.lang.reflect.Method method = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
            method.setAccessible(true);
            boolean reflectedResult = (boolean) method.invoke(emptyMap);
            assertFalse("Reflectively invoked useCopyIterator() should return false", reflectedResult);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
