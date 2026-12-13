package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_11_SUTest {

    @Test
    public void testGetClassLoaderForClassUtilities() {
        // Verify that the loader returned for a known class is the class's own loader.
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        ClassLoader actual = ClassUtilities.getClassLoader(ClassUtilities.class);
        assertSame("ClassUtilities.getClassLoader should return the class's own loader",
                expected, actual);
    }

    @Test
    public void testGetClassLoaderForTestClass() {
        // Verify that the loader returned for the test class itself matches its loader.
        ClassLoader expected = this.getClass().getClassLoader();
        ClassLoader actual = ClassUtilities.getClassLoader(this.getClass());
        assertSame("ClassUtilities.getClassLoader should work for arbitrary classes",
                expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetClassLoaderWithNullAnchorThrowsException() {
        // Verify that passing a null anchor class results in an IllegalArgumentException.
        ClassUtilities.getClassLoader(null);
    }
}
