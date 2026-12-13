package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_loadResourceAsBytes_14_SBDUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ----- Happy path: load an existing resource (the .class file of this test) -----
        String classResource = ClassUtilities_loadResourceAsBytes_14_SBDUTest.class
                .getName()
                .replace('.', '/')
                + ".class";

        byte[] bytes = ClassUtilities.loadResourceAsBytes(classResource);
        assertNotNull("Returned byte array should not be null for an existing resource", bytes);
        assertTrue("Returned byte array should contain data for an existing resource", bytes.length > 0);

        // ----- Error case 1: resource does not exist -----
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException when loading a missing resource");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ----- Error case 2: null argument -----
        try {
            ClassUtilities.loadResourceAsBytes(null);
            fail("Expected NullPointerException when resourceName is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
