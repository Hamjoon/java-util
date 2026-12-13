package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CompactMap_compactSize_Test {

    /**
     * Simple subclass that exposes the protected {@code compactSize()} method.
     * <p>
     * The exposing method must invoke {@code compactSize()} directly (not {@code super.compactSize()})
     * so that any overriding implementation in further subclasses is honoured.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {

        int exposedCompactSize() {
            // Call the (potentially overridden) protected method, not the superclass implementation.
            return compactSize();
        }
    }

    /**
     * Subclass that forces an illegal compact size (< 2) to test constructor validation.
     */
    private static class BadCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected int compactSize() {
            // illegal, must be >= 2
            return 1;
        }
    }

    /**
     * Subclass that overrides {@code compactSize()} to return a custom value (100).
     * It extends {@link ExposedCompactMap} so the test can call the exposing method.
     */
    private static class CustomCompactMap<K, V> extends ExposedCompactMap<K, V> {

        @Override
        protected int compactSize() {
            return 100;
        }
    }

    @Test
    @DisplayName("Default compactSize() returns 80")
    void testDefaultCompactSize() {
        ExposedCompactMap<String, String> map = new ExposedCompactMap<>();
        assertEquals(80, map.exposedCompactSize(), "The default implementation of compactSize() should return 80.");
    }

    @Test
    @DisplayName("CompactMap default constructor succeeds when compactSize() >= 2")
    void testConstructorSucceedsWithValidCompactSize() {
        // The default CompactMap uses the overridden compactSize() from ExposedCompactMap (80),
        // which satisfies the constructor's pre‑condition.
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();
        assertNotNull(map, "Map instance should be created successfully.");
        assertTrue(map.isEmpty(), "Newly created map should be empty.");
    }

    @Test
    @DisplayName("CompactMap constructor throws IllegalStateException when compactSize() < 2")
    void testConstructorFailsWithInvalidCompactSize() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, BadCompactMap::new, "Constructor should reject a compactSize() less than 2.");
        assertEquals("compactSize() must be >= 2", ex.getMessage(), "Exception message should match the contract.");
    }

    @Test
    @DisplayName("compactSize() accessible via reflection and returns 80")
    void testCompactSizeViaReflection() throws Exception {
        // Use an anonymous subclass that does NOT override compactSize()
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        // Obtain the protected method via reflection
        Method compactSizeMethod = CompactMap.class.getDeclaredMethod("compactSize");
        compactSizeMethod.setAccessible(true);
        // Invoke on the instance and verify the returned value
        Object result = compactSizeMethod.invoke(map);
        assertTrue(result instanceof Integer, "Result should be an Integer.");
        assertEquals(80, result, "Reflection call to compactSize() should return the default value 80.");
    }

    @Test
    @DisplayName("Subclass overriding compactSize() returns the overridden value (100)")
    void testOverrideCompactSize() {
        CustomCompactMap<String, String> map = new CustomCompactMap<>();
        // Use the exposing subclass to call the protected method
        int size = ((ExposedCompactMap<String, String>) map).exposedCompactSize();
        assertEquals(100, size, "Overridden compactSize() should return the custom value 100.");
    }

    @Test
    @DisplayName("Subclass without overriding inherits default compactSize() = 80")
    void testInheritedCompactSize() throws Exception {
        // Anonymous subclass that does not override compactSize()
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        // Invoke the protected method via reflection
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        int size = (int) m.invoke(map);
        assertEquals(80, size, "Subclass without override should inherit the default compactSize() of 80.");
    }

    @ParameterizedTest(name = "[{index}] compactSize() returns {1}")
    @CsvSource({ "ExposedCompactMap,80", "CustomCompactMap,100" })
    @DisplayName("Parameterized test for different compactSize() implementations")
    void parameterizedCompactSizeTest(String className, int expected) throws Exception {
        CompactMap<?, ?> map;
        switch(className) {
            case "ExposedCompactMap":
                map = new ExposedCompactMap<>();
                break;
            case "CustomCompactMap":
                map = new CustomCompactMap<>();
                break;
            default:
                throw new IllegalArgumentException("Unsupported class: " + className);
        }
        // Use reflection to call the protected method (works for any subclass)
        Method m = CompactMap.class.getDeclaredMethod("compactSize");
        m.setAccessible(true);
        int actual = (int) m.invoke(map);
        assertEquals(expected, actual, "compactSize() should return the expected value for " + className);
    }
}
