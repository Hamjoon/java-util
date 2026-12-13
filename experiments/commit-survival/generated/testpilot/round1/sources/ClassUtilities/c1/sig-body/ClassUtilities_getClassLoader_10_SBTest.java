package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_getClassLoader_10_SBTest {

    @Test
    public void testGetClassLoader() {
        // Obtain the expected ClassLoader directly from the ClassUtilities class.
        ClassLoader expected = ClassUtilities.class.getClassLoader();

        // Call the method under test.
        ClassLoader actual = ClassUtilities.getClassLoader();

        // Verify that the returned ClassLoader is not null.
        assertNotNull("ClassLoader should not be null", actual);

        // Verify that the returned ClassLoader is the same instance as the one obtained from the class.
        assertSame("ClassLoader should be the same as ClassUtilities.class.getClassLoader()", expected, actual);

        // Additionally, use a Hamcrest matcher for the same-instance check.
        assertThat("ClassLoader should be the same instance (Hamcrest)", actual, Matchers.sameInstance(expected));
    }
}
