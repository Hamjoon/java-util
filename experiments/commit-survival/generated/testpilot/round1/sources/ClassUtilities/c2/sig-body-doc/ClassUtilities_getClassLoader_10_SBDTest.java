package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Exercise the method under test
        ClassLoader loader = ClassUtilities.getClassLoader();

        // Verify that a non‑null ClassLoader is returned
        assertNotNull("ClassUtilities.getClassLoader() should never return null", loader);

        // Verify that the returned loader is the same one that loaded ClassUtilities itself.
        // This is the expected default behaviour when no special OSGi/JPMS handling is present.
        assertSame("Returned ClassLoader should be the same as ClassUtilities' own ClassLoader",
                ClassUtilities.class.getClassLoader(),
                loader);
    }
}
