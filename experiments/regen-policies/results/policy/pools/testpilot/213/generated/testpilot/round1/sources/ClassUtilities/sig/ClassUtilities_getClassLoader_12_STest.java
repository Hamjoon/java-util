package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_12_STest {

    @Test
    public void testGetClassLoader() {
        // 1. Bootstrap classes (e.g., java.lang.String) are loaded by the bootstrap class loader,
        //    which is represented as null in the ClassLoader hierarchy.
        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        assertNull("Bootstrap class should have a null ClassLoader", stringLoader);

        // 2. A user‑defined class (this test class) should be loaded by a non‑null ClassLoader.
        ClassLoader thisClassLoader = ClassUtilities.getClassLoader(ClassUtilities_getClassLoader_12_STest.class);
        assertNotNull("Test class should have a non‑null ClassLoader", thisClassLoader);
        // The returned loader must be the same instance that loaded the test class.
        assertSame("Returned ClassLoader must be the one that loaded the test class",
                ClassUtilities_getClassLoader_12_STest.class.getClassLoader(),
                thisClassLoader);

        // 3. When a null anchor is supplied the utility should fall back to the thread context
        //    ClassLoader. Verify that behaviour.
        ClassLoader threadContextLoader = Thread.currentThread().getContextClassLoader();
        ClassLoader nullAnchorLoader = ClassUtilities.getClassLoader(null);
        assertSame("Null anchor should yield the thread context ClassLoader",
                threadContextLoader,
                nullAnchorLoader);
    }
}
