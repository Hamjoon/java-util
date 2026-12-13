package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashSet}.
 * The test accesses the method via reflection (allowed because the test class is in the same
 * package) and verifies that a newly‑created {@code CompactCIHashSet} reports itself as
 * case‑insensitive.
 */
public class CompactCIHashSet_isCaseInsensitive_1_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Arrange: create a default CompactCIHashSet instance
        CompactCIHashSet<String> set = new CompactCIHashSet<>();

        // Act: obtain the protected method via reflection and invoke it
        Method isCaseInsensitiveMethod = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        // The method is protected, so we need to make it accessible
        isCaseInsensitiveMethod.setAccessible(true);
        boolean result = (boolean) isCaseInsensitiveMethod.invoke(set);

        // Assert: the method should report true (the set is case‑insensitive)
        assertTrue("CompactCIHashSet should be case‑insensitive", result);

        // Additional sanity check: verify the method really is protected
        int modifiers = isCaseInsensitiveMethod.getModifiers();
        assertTrue("Method isCaseInsensitive should be protected",
                Modifier.isProtected(modifiers));
    }
}
