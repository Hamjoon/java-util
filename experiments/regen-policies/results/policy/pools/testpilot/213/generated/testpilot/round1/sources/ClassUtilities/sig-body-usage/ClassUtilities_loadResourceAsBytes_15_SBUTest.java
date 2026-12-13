package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_loadResourceAsBytes_15_SBUTest {

    @Test
    public void testLoadResourceAsBytes() {
        // ---- Positive case: load a known class file from the JDK ----
        // The class file for java.lang.String is always present on the classpath.
        byte[] data = ClassUtilities.loadResourceAsBytes("java/lang/String.class");
        assertNotNull("Returned byte array should not be null", data);
        assertTrue("Returned byte array should contain data", data.length > 0);

        // Verify the class file starts with the standard Java class file magic number 0xCAFEBABE
        assertEquals("First byte should be 0xCA", (byte) 0xCA, data[0]);
        assertEquals("Second byte should be 0xFE", (byte) 0xFE, data[1]);
        assertEquals("Third byte should be 0xBA", (byte) 0xBA, data[2]);
        assertEquals("Fourth byte should be 0xBE", (byte) 0xBE, data[3]);

        // ---- Negative case: request a non‑existent resource ----
        try {
            ClassUtilities.loadResourceAsBytes("nonexistent_resource_12345.xyz");
            fail("Expected IllegalArgumentException when resource does not exist");
        } catch (IllegalArgumentException e) {
            // The exception message should contain the resource name we asked for.
            assertThat(e.getMessage(), Matchers.containsString("Resource not found"));
        }
    }
}
