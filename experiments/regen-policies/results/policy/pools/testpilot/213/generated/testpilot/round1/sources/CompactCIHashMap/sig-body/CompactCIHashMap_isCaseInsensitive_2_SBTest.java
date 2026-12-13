package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCIHashMap}.
 * The method is expected to be {@code protected} and to always return {@code true}.
 */
public class CompactCIHashMap_isCaseInsensitive_2_SBTest {

    @Test
    public void testIsCaseInsensitive() {
        // Create an instance of the class under test.
        CompactCIHashMap<String, String> map = new CompactCIHashMap<>();

        try {
            // Obtain the protected method via reflection.
            Method isCaseInsensitiveMethod = CompactCIHashMap.class.getDeclaredMethod("isCaseInsensitive");

            // Verify that the method is indeed protected.
            assertTrue("Method should be protected",
                    Modifier.isProtected(isCaseInsensitiveMethod.getModifiers()));

            // Make the method accessible and invoke it.
            isCaseInsensitiveMethod.setAccessible(true);
            boolean result = (boolean) isCaseInsensitiveMethod.invoke(map);

            // The contract of the method states it must return true.
            assertTrue("isCaseInsensitive() should return true", result);
        } catch (Exception e) {
            // Any reflection failure should cause the test to fail.
            fail("Reflection failed: " + e);
        }
    }
}
