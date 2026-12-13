package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The method is protected, so we access it via reflection.
 *
 * The contract of {@code useCopyIterator()} (as defined in the library) is that a newly
 * created map does **not** use a copy‑iterator – it returns {@code false}. This test
 * verifies that behaviour.
 */
public class CompactCILinkedMap_useCopyIterator_3_STest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create an empty CompactCILinkedMap
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        // Obtain the protected method via reflection
        Method useCopyIteratorMethod = CompactCILinkedMap.class
                .getDeclaredMethod("useCopyIterator");
        useCopyIteratorMethod.setAccessible(true);

        // Invoke the method on the fresh map instance
        Boolean result = (Boolean) useCopyIteratorMethod.invoke(map);

        // A newly created map should not use a copy iterator
        assertFalse("useCopyIterator() should return false for a fresh map", result);
    }
}
