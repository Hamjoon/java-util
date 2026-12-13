package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code compactSize()} method of {@link CompactSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactSet_compactSize_19_SBTest {

    @Test
    public void testCompactSize() {
        // Arrange: create a CompactSet instance (type parameter is irrelevant for this test)
        CompactSet<Integer> set = new CompactSet<>();

        // Act: invoke the protected compactSize() method via reflection
        int actualSize;
        try {
            Method compactSizeMethod = CompactSet.class.getDeclaredMethod("compactSize");
            compactSizeMethod.setAccessible(true);
            actualSize = (int) compactSizeMethod.invoke(set);
        } catch (Exception e) {
            // If reflection fails, the test should fail
            fail("Unable to invoke CompactSet.compactSize(): " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Assert: the returned size should match the default defined in CompactMap
        assertEquals("compactSize() should return the default compact size",
                CompactMap.DEFAULT_COMPACT_SIZE, actualSize);
    }
}
