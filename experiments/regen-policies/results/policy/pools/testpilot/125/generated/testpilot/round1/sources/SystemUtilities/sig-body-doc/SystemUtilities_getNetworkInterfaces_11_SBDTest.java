package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.SocketException;
import java.util.List;

import static org.junit.Assert.*;

public class SystemUtilities_getNetworkInterfaces_11_SBDTest {

    @Test
    public void testGetNetworkInterfaces() throws SocketException, ReflectiveOperationException {
        // Invoke the method under test
        List<?> interfaces = SystemUtilities.getNetworkInterfaces();

        // Basic sanity checks
        assertNotNull("Result list must not be null", interfaces);
        assertFalse("Result list must contain at least one interface (e.g., loopback)", interfaces.isEmpty());

        boolean foundLoopback = false;

        // Inspect each NetworkInfo instance via reflection (avoids dependence on getters)
        for (Object info : interfaces) {
            Class<?> infoClass = info.getClass();

            // name field
            Field nameField = infoClass.getDeclaredField("name");
            nameField.setAccessible(true);
            Object name = nameField.get(info);
            assertNotNull("NetworkInfo.name must not be null", name);

            // displayName field
            Field displayField = infoClass.getDeclaredField("displayName");
            displayField.setAccessible(true);
            Object displayName = displayField.get(info);
            assertNotNull("NetworkInfo.displayName must not be null", displayName);

            // addresses field (should be a List, may be empty but never null)
            Field addressesField = infoClass.getDeclaredField("addresses");
            addressesField.setAccessible(true);
            Object addresses = addressesField.get(info);
            assertNotNull("NetworkInfo.addresses must not be null", addresses);

            // loopback field
            Field loopbackField = infoClass.getDeclaredField("loopback");
            loopbackField.setAccessible(true);
            boolean isLoopback = (boolean) loopbackField.get(info);
            if (isLoopback) {
                foundLoopback = true;
            }
        }

        // At least one loopback interface should be present on any JVM
        assertTrue("At least one loopback interface should be reported", foundLoopback);
    }
}
