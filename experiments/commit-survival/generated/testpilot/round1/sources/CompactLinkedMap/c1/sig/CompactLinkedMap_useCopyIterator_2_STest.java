package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactLinkedMap}.
 * The method returns the value of the internal static flag that determines whether
 * the map should create a copy of its entry set when iterating.  The test verifies
 * the default value and that the flag can be changed via reflection (simulating the
 * effect of the internal configuration mechanism).
 */
public class CompactLinkedMap_useCopyIterator_2_STest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create a map instance – protected method is accessible because we are in the same package.
        CompactLinkedMap<String, String> map = new CompactLinkedMap<>();

        // Access the private static field that backs the protected method.
        Field flagField = CompactLinkedMap.class.getDeclaredField("useCopyIterator");
        flagField.setAccessible(true);

        // Preserve the original value so we can restore it after the test.
        boolean originalValue = (boolean) flagField.get(null);

        try {
            // 1. Verify the default behavior (the flag is whatever the library ships with).
            boolean defaultResult = map.useCopyIterator();
            assertThat("Default useCopyIterator() value should match the static flag",
                    defaultResult, is(originalValue));

            // 2. Change the flag to the opposite value and verify the method reflects the change.
            boolean newValue = !originalValue;
            flagField.set(null, newValue);

            boolean afterChange = map.useCopyIterator();
            assertThat("useCopyIterator() should reflect the updated static flag",
                    afterChange, is(newValue));
        } finally {
            // Restore the original flag to avoid side‑effects for other tests.
            flagField.set(null, originalValue);
        }
    }
}
