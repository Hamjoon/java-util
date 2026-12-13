package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_12_SDUTest {

    @Test
    public void testGetClassLoader() {
        // The ClassLoader for a user‑defined class should be the same as its own loader.
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        ClassLoader actual = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertSame("ClassUtilities.getClassLoader should return the class's own loader", expected, actual);

        // For a core JDK class like java.lang.String, the method returns the system
        // class loader (the bootstrap loader is represented by null, but the utility
        // method falls back to the system loader). Verify that behavior.
        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        ClassLoader systemLoader = ClassLoader.getSystemClassLoader();
        assertSame("ClassUtilities.getClassLoader should return the system class loader for bootstrap‑loaded classes",
                systemLoader, stringLoader);
    }
}
