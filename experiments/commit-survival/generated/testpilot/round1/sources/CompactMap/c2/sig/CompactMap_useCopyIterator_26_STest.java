package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code useCopyIterator()} method of {@link CompactMap}.
 * The test accesses the method directly (package‑private access) and also
 * manipulates the internal flag via reflection to verify that the method
 * reflects the current state.
 */
public class CompactMap_useCopyIterator_26_STest {

    @Test
    public void testUseCopyIterator() throws Exception {
        // Create an empty CompactMap – the default state should NOT use a copy iterator.
        CompactMap<String, Integer> map = new CompactMap<>();

        // The protected method is visible because this test class is in the same package.
        boolean defaultValue = map.useCopyIterator();
        assertFalse("By default CompactMap should not use a copy iterator", defaultValue);

        // Locate the private boolean field that backs the useCopyIterator flag.
        // The actual field name in the current library version is "copyIterator".
        // If the name changes, the test will fail, which is acceptable because the
        // contract of useCopyIterator() would have changed as well.
        Field copyIterField = CompactMap.class.getDeclaredField("copyIterator");
        copyIterField.setAccessible(true);

        // Flip the flag to true and verify the method reflects the change.
        copyIterField.setBoolean(map, true);
        assertTrue("After setting the internal flag to true, useCopyIterator() must return true",
                map.useCopyIterator());

        // Reset the flag to false and verify again.
        copyIterField.setBoolean(map, false);
        assertFalse("After resetting the internal flag to false, useCopyIterator() must return false",
                map.useCopyIterator());
    }
}
