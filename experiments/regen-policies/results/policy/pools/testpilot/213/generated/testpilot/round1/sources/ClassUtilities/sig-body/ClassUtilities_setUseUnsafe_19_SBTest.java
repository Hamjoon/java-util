package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ClassUtilities#setUseUnsafe(boolean)}.
 * The test verifies that the internal static flag {@code useUnsafe}
 * reflects the value passed to the method and that toggling the flag
 * works correctly in a single test method.
 */
public class ClassUtilities_setUseUnsafe_19_SBTest {

    @Test
    public void testSetUseUnsafe() throws Exception {
        // -----------------------------------------------------------------
        // 1. Force the flag to a known state (false) and verify.
        // -----------------------------------------------------------------
        ClassUtilities.setUseUnsafe(false);
        Field useUnsafeField = ClassUtilities.class.getDeclaredField("useUnsafe");
        useUnsafeField.setAccessible(true);
        boolean flag = (boolean) useUnsafeField.get(null);
        assertFalse("useUnsafe should be false after setUseUnsafe(false)", flag);

        // -----------------------------------------------------------------
        // 2. Enable unsafe usage and verify the flag becomes true.
        // -----------------------------------------------------------------
        ClassUtilities.setUseUnsafe(true);
        flag = (boolean) useUnsafeField.get(null);
        assertTrue("useUnsafe should be true after setUseUnsafe(true)", flag);

        // -----------------------------------------------------------------
        // 3. Disable unsafe usage again and verify the flag returns to false.
        // -----------------------------------------------------------------
        ClassUtilities.setUseUnsafe(false);
        flag = (boolean) useUnsafeField.get(null);
        assertFalse("useUnsafe should be false after second setUseUnsafe(false)", flag);
    }
}
