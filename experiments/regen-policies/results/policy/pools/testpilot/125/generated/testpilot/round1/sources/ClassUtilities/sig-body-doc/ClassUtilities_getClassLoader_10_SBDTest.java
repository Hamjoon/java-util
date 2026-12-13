package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getClassLoader_10_SBDTest {

    @Test
    public void testGetClassLoader() {
        // Exercise the method under test
        ClassLoader actual = ClassUtilities.getClassLoader();

        // Verify that a ClassLoader is returned
        assertNotNull("ClassUtilities.getClassLoader() must not return null", actual);

        // Verify that the returned ClassLoader is the one that loaded ClassUtilities
        ClassLoader expected = ClassUtilities.class.getClassLoader();
        assertSame("ClassUtilities.getClassLoader() should return the ClassLoader that loaded ClassUtilities",
                expected, actual);
    }
}
