package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The current implementation returns {@code null}, so the test verifies this behavior.
 */
public class CompactCIHashSet_getNewSet_2_SBTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Arrange: create an instance of the class under test
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Act: use reflection to invoke the protected getNewSet() method
        Method getNewSetMethod = CompactCIHashSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);
        Object result = getNewSetMethod.invoke(set);

        // Assert: the method should return null as per its current implementation
        assertNull("CompactCIHashSet#getNewSet() should return null", result);
    }
}
