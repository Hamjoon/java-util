package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactCILinkedMap}.
 * The method is expected to return {@code false} by default.
 */
public class CompactCILinkedMap_useCopyIterator_3_SBTest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create a plain instance of the class under test.
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();

        // Access the protected method via reflection.
        Method useCopyIteratorMethod = CompactCILinkedMap.class
                .getDeclaredMethod("useCopyIterator");
        useCopyIteratorMethod.setAccessible(true);

        // Invoke the method and capture the result.
        boolean result = (Boolean) useCopyIteratorMethod.invoke(map);

        // Verify that the default implementation returns false.
        assertFalse("CompactCILinkedMap.useCopyIterator() should return false by default", result);
    }
}
