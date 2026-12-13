package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_getSingleValueKey_Test {

    /**
     * Verify that the default implementation of {@code getSingleValueKey()}
     * returns the constant {@code "id"}.
     */
    @Test
    void defaultSingleValueKey_isId() throws Exception {
        // Create a plain CompactMap instance (using the no‑arg constructor)
        CompactMap<String, Object> map = new CompactMap<>();
        // Access the protected method via reflection
        Method m = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        m.setAccessible(true);
        Object result = m.invoke(map);
        assertEquals("id", result, "The default single value key should be the constant \"id\"");
    }

    /**
     * Verify that a subclass can override {@code getSingleValueKey()}
     * and that the overridden value is returned.
     */
    @Test
    void overriddenSingleValueKey_isReturned() throws Exception {
        // Anonymous subclass that overrides the protected method
        CompactMap<String, Object> map = new CompactMap<String, Object>() {

            @Override
            protected String getSingleValueKey() {
                return "customKey";
            }
        };
        // Use reflection to call the (overridden) protected method
        Method m = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        m.setAccessible(true);
        Object result = m.invoke(map);
        assertEquals("customKey", result, "The overridden single value key should be returned");
    }

    /**
     * When the map is instantiated with a non‑String key type (e.g., {@code Integer}),
     * the default implementation attempts to cast the constant {@code "id"} to {@code K},
     * which results in a {@link ClassCastException}. This test confirms that the
     * exception is thrown.
     */
    @Test
    void nonStringKeyType_throwsClassCastException() throws Exception {
        // CompactMap with Integer key type
        CompactMap<Integer, Object> map = new CompactMap<>();
        // Access the protected method via reflection
        Method m = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        m.setAccessible(true);
        // The invocation should throw a ClassCastException because "id" cannot be cast to Integer
        assertThrows(ClassCastException.class, () -> {
            try {
                m.invoke(map);
            } catch (Exception e) {
                // unwrap InvocationTargetException to get the real cause
                throw e.getCause();
            }
        }, "Calling getSingleValueKey() on a CompactMap<Integer, ?> should throw ClassCastException");
    }

    /**
     * When the map is instantiated with a non‑String key type (e.g., {@code Integer}),
     * the default implementation returns the constant {@code "id"} without attempting
     * to cast it to the key type. Therefore no {@link ClassCastException} is thrown.
     * This test verifies that the method simply returns the constant value.
     */
    @Test
    void nonStringKeyType_returnsIdWithoutException() throws Exception {
        // CompactMap with Integer key type
        CompactMap<Integer, Object> map = new CompactMap<>();
        // Access the protected method via reflection
        Method m = CompactMap.class.getDeclaredMethod("getSingleValueKey");
        m.setAccessible(true);
        Object result = m.invoke(map);
        assertEquals("id", result, "Calling getSingleValueKey() on a CompactMap<Integer, ?> should return the constant \"id\"");
    }
}
