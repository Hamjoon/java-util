package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.net.SocketException;
import java.util.List;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SystemUtilities_getNetworkInterfaces_12_STest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException {
        // Invoke the method under test
        List<?> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("The returned list must not be null", interfaces);
        assertTrue("The returned object must be a List", interfaces instanceof List);

        // If there are entries, verify they are of the expected type and contain sensible data
        if (!interfaces.isEmpty()) {
            Object first = interfaces.get(0);
            // The concrete type should be SystemUtilities.NetworkInfo
            assertEquals("Elements should be of type SystemUtilities.NetworkInfo",
                    SystemUtilities.NetworkInfo.class, first.getClass());

            // Try to read the network interface name via a getter or a field
            try {
                // Prefer a public getter if it exists
                Method getName = first.getClass().getMethod("getName");
                Object name = getName.invoke(first);
                assertNotNull("NetworkInfo name (via getter) must not be null", name);
                assertTrue("NetworkInfo name should be a String", name instanceof String);
                assertFalse("NetworkInfo name should not be empty", ((String) name).isEmpty());
            } catch (NoSuchMethodException e) {
                // Fall back to a direct field access if no getter is present
                try {
                    Field nameField = first.getClass().getDeclaredField("name");
                    nameField.setAccessible(true);
                    Object name = nameField.get(first);
                    assertNotNull("NetworkInfo name (via field) must not be null", name);
                    assertTrue("NetworkInfo name field should be a String", name instanceof String);
                    assertFalse("NetworkInfo name field should not be empty", ((String) name).isEmpty());
                } catch (NoSuchFieldException | IllegalAccessException ex) {
                    fail("Unable to access name field: " + ex);
                }
            } catch (Exception e) {
                fail("Unexpected exception while inspecting NetworkInfo: " + e);
            }
        }
    }
}
