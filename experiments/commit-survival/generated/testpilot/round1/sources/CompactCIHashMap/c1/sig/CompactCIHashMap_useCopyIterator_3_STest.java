package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Test for the protected {@code useCopyIterator()} method of {@link CompactCIHashMap}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashMap_useCopyIterator_3_STest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create a fresh map – it should not be using a copy iterator yet.
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        // Obtain the protected method via reflection.
        Method useCopyIteratorMethod = CompactCIHashMap.class.getDeclaredMethod("useCopyIterator");
        useCopyIteratorMethod.setAccessible(true);

        // Invoke the method on the map instance.
        boolean usesCopy = (Boolean) useCopyIteratorMethod.invoke(map);

        // Verify the expected default behaviour.
        assertFalse("A newly created CompactCIHashMap should not use a copy iterator", usesCopy);
    }
}
