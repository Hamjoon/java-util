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

        // The bootstrap class loader is represented by null in the JVM.
        // For a core JDK class like java.lang.String, the method should return null.
        ClassLoader stringLoader = ClassUtilities.getClassLoader(String.class);
        assertNull("ClassUtilities.getClassLoader should return null for bootstrap‑loaded classes", stringLoader);
    }
}
