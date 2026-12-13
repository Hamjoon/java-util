package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactLinkedMap_useCopyIterator_2_SBTest {

    // Subclass that overrides the protected method to return true
    private static class MyMap extends CompactLinkedMap<Object, Object> {
        @Override
        protected boolean useCopyIterator() {
            return true;
        }
    }

    @Test
    public void testUseCopyIterator() {
        // Default CompactLinkedMap should return false
        CompactLinkedMap<String, Integer> defaultMap = new CompactLinkedMap<>();
        assertFalse("Default CompactLinkedMap.useCopyIterator() should be false",
                defaultMap.useCopyIterator());

        // Subclass that overrides the method should return true
        MyMap overriddenMap = new MyMap();
        assertTrue("Overridden CompactLinkedMap.useCopyIterator() should be true",
                overriddenMap.useCopyIterator());
    }
}
