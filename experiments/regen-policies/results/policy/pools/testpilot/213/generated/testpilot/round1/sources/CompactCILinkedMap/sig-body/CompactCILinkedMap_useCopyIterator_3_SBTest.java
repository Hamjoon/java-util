package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_useCopyIterator_3_SBTest {

    /**
     * Subclass that exposes the protected {@code useCopyIterator()} method as public
     * so that it can be invoked from the test.
     */
    private static class ExposedMap<K, V> extends CompactCILinkedMap<K, V> {
        public boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        ExposedMap<String, Integer> map = new ExposedMap<>();

        // The default implementation of useCopyIterator() is expected to return false.
        boolean result = map.callUseCopyIterator();

        assertFalse("useCopyIterator() should return false by default", result);
    }
}
