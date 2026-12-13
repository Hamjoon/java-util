package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original context ClassLoader so we can restore it after the test
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        try {
            // -----------------------------------------------------------------
            // 1) When a thread‑context ClassLoader is present it must be returned.
            // -----------------------------------------------------------------
            ClassLoader customContext = new ClassLoader(null) { };
            Thread.currentThread().setContextClassLoader(customContext);

            ClassLoader fromContext = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("Expected the thread‑context ClassLoader to be returned", customContext, fromContext);

            // -----------------------------------------------------------------
            // 2) When the thread‑context ClassLoader is null the method should fall
            //    back to the ClassLoader that loaded the supplied anchor class.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);

            ClassLoader anchorLoader = ClassUtilities.class.getClassLoader();
            ClassLoader fromAnchor = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame("Expected the anchor class's ClassLoader to be returned when context is null",
                       anchorLoader, fromAnchor);
        } finally {
            // Restore the original context ClassLoader to avoid side‑effects on other tests
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
