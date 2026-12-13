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
        // 1. Bootstrap class (no class loader) should return the literal "bootstrap"
        String bootstrap = ReflectionUtils.getClassLoaderName(String.class);
        assertEquals("bootstrap", bootstrap);

        // 2. A class loaded by the application/system class loader should return a non‑null name
        //    that contains a known identifier for the app class loader. The exact class loader
        //    implementation varies between JDK versions, so we accept any of the common names.
        String thisClassLoaderName = ReflectionUtils.getClassLoaderName(ReflectionUtils_getClassLoaderName_15_STest.class);
        assertNotNull(thisClassLoaderName);
        assertThat(thisClassLoaderName, Matchers.anyOf(
                Matchers.containsString("AppClassLoader"),
                Matchers.containsString("Launcher"),
                Matchers.containsString("ClassLoaders$AppClassLoader")
        ));

        // 3. Passing a null argument should throw a NullPointerException (the current behaviour of the method)
        try {
            ReflectionUtils.getClassLoaderName(null);
            fail("Expected NullPointerException when passing null to getClassLoaderName");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
