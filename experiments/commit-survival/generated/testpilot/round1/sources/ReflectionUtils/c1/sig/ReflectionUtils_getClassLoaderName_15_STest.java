package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#getClassLoaderName(Class)}.
 */
public class ReflectionUtils_getClassLoaderName_15_STest {

    @Test
    public void testGetClassLoaderName() {
        // Bootstrap classes (e.g., java.lang.Object) are loaded by the bootstrap class loader,
        // which is represented as {@code null} in the JVM.  The utility method should therefore
        // return {@code null} for such classes.
        String bootstrapName = ReflectionUtils.getClassLoaderName(Object.class);
        assertNull("Bootstrap class loader should be represented as null", bootstrapName);

        // A user‑defined class (this test class) is loaded by the application class loader.
        // The exact string representation may vary between JDK versions, but it must be
        // non‑null and non‑empty.
        String userClassName = ReflectionUtils.getClassLoaderName(ReflectionUtils_getClassLoaderName_15_STest.class);
        assertNotNull("User‑defined class should have a class loader name", userClassName);
        assertThat("Class loader name should not be empty", userClassName, Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
