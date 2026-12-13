package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SDUTest {

    @Test
    public void testGetClassLoader() {
        // Preserve the original thread‑context ClassLoader so we can restore it after the test.
        ClassLoader originalContext = Thread.currentThread().getContextClassLoader();

        // Create a distinct dummy ClassLoader to act as the thread‑context loader.
        ClassLoader dummyContext = new ClassLoader(null) {};

        try {
            // -----------------------------------------------------------------
            // 1. When the thread‑context ClassLoader is null and an anchor class
            //    is supplied, the method should return that class's own
            //    ClassLoader.
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(null);
            ClassLoader anchorLoader = ClassUtilities.class.getClassLoader();
            ClassLoader fromAnchor = ClassUtilities.getClassLoader(ClassUtilities.class);
            assertSame(
                "Expected the anchor class's ClassLoader to be returned when the thread‑context loader is null",
                anchorLoader,
                fromAnchor
            );

            // -----------------------------------------------------------------
            // 2. When the anchor class is null, the method should fall back to the
            //    thread‑context ClassLoader (the dummy we just installed).
            // -----------------------------------------------------------------
            Thread.currentThread().setContextClassLoader(dummyContext);
            ClassLoader fromNull = ClassUtilities.getClassLoader(null);
            assertSame(
                "Expected the thread‑context ClassLoader to be returned when anchor is null",
                dummyContext,
                fromNull
            );
        } finally {
            // Restore the original context to avoid side‑effects for other tests.
            Thread.currentThread().setContextClassLoader(originalContext);
        }
    }
}
