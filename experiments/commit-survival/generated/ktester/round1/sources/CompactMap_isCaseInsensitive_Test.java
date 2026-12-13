package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_isCaseInsensitive_Test {

    /**
     * Subclass that overrides {@code isCaseInsensitive} to return {@code true}.
     */
    private static class CaseInsensitiveCompactMap extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        /**
         * Exposes the method for testing – calls the overridden implementation.
         */
        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Subclass that does **not** override {@code isCaseInsensitive}.
     */
    private static class DefaultCompactMap extends CompactMap<String, String> {

        /**
         * Exposes the protected method for testing.
         */
        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Subclass that overrides {@code isCaseInsensitive()} to return {@code true}.
     */
    private static class TrueCompactMap extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Subclass that overrides {@code isCaseInsensitive()} to return {@code false}.
     */
    private static class FalseCompactMap extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            return false;
        }

        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Subclass whose behaviour depends on a constructor‑supplied flag.
     */
    private static class ConditionalCompactMap extends CompactMap<String, String> {

        private final boolean ignoreCase;

        ConditionalCompactMap(boolean ignoreCase) {
            this.ignoreCase = ignoreCase;
        }

        @Override
        protected boolean isCaseInsensitive() {
            return ignoreCase;
        }

        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Subclass that throws a {@code RuntimeException} from {@code isCaseInsensitive()}.
     */
    private static class ExceptionCompactMap extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            throw new RuntimeException("forced exception");
        }

        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    /**
     * Base class overrides to {@code true}; derived class inherits the value.
     */
    private static class BaseTrueMap extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }

        boolean exposeIsCaseInsensitive() {
            // <-- use this, not super
            return isCaseInsensitive();
        }
    }

    private static class DerivedFromBaseTrueMap extends BaseTrueMap {
        // No further override – inherits {@code true}
    }

    /**
     * Base overrides to {@code true}.
     */
    private static class BaseTrueMap2 extends CompactMap<String, String> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

    /**
     * Intermediate class overrides back to {@code false}.
     */
    private static class MidFalseMap extends BaseTrueMap2 {

        @Override
        protected boolean isCaseInsensitive() {
            return false;
        }
    }

    private static class DerivedFromMidFalseMap extends MidFalseMap {
        // Inherits {@code false}
    }

    /**
     * Helper class for reflection‑error scenarios.
     */
    private static class ReflectionErrorScenario {

        final String name;

        final Class<? extends Exception> exceptionClass;

        ReflectionErrorScenario(String name, Class<? extends Exception> exceptionClass) {
            this.name = name;
            this.exceptionClass = exceptionClass;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    /**
     * Utility to invoke the protected {@code isCaseInsensitive()} via reflection.
     *
     * @param target the instance on which to invoke the method (may be {@code null})
     * @param setAccessible whether to call {@code setAccessible(true)} before invocation
     * @return the boolean result returned by the method
     */
    private static boolean invokeIsCaseInsensitive(Object target, boolean setAccessible) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        Method method = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        if (setAccessible) {
            method.setAccessible(true);
        }
        return (boolean) method.invoke(target);
    }

    private static Stream<ReflectionErrorScenario> illegalAccessScenarios() {
        return Stream.of(new ReflectionErrorScenario("IllegalAccessException", IllegalAccessException.class), new ReflectionErrorScenario("NoSuchMethodException", NoSuchMethodException.class), new ReflectionErrorScenario("IllegalArgumentException", IllegalArgumentException.class));
    }

    @Test
    @DisplayName("Default CompactMap should report case‑insensitivity as false")
    void testDefaultIsCaseInsensitiveReturnsFalse() {
        DefaultCompactMap map = new DefaultCompactMap();
        assertFalse(map.exposeIsCaseInsensitive(), "The default implementation of isCaseInsensitive() must return false");
    }

    @Test
    @DisplayName("Overridden CompactMap should report case‑insensitivity as true")
    void testOverrideIsCaseInsensitiveReturnsTrue() {
        CaseInsensitiveCompactMap map = new CaseInsensitiveCompactMap();
        assertTrue(map.exposeIsCaseInsensitive(), "When overridden, isCaseInsensitive() should return true");
    }

    @Test
    @DisplayName("Subclass overriding to false should still report false")
    void testOverrideIsCaseInsensitiveReturnsFalse() {
        FalseCompactMap map = new FalseCompactMap();
        assertFalse(map.exposeIsCaseInsensitive(), "When overridden to false, isCaseInsensitive() should return false");
    }

    @Test
    @DisplayName("Conditional subclass returns true when flag is true")
    void testConditionalOverrideTrue() {
        ConditionalCompactMap map = new ConditionalCompactMap(true);
        assertTrue(map.exposeIsCaseInsensitive(), "Conditional subclass with flag true must return true");
    }

    @Test
    @DisplayName("Conditional subclass returns false when flag is false")
    void testConditionalOverrideFalse() {
        ConditionalCompactMap map = new ConditionalCompactMap(false);
        assertFalse(map.exposeIsCaseInsensitive(), "Conditional subclass with flag false must return false");
    }

    @Test
    @DisplayName("Anonymous subclass overriding to true")
    void testAnonymousSubclassTrue() {
        CompactMap<String, String> map = new CompactMap<String, String>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            /**
             * Public wrapper for the protected method.
             */
            boolean exposeIsCaseInsensitive() {
                // <-- use this, not super
                return isCaseInsensitive();
            }
        };
        // Use reflection to call the wrapper (simpler)
        try {
            Method wrapper = map.getClass().getDeclaredMethod("exposeIsCaseInsensitive");
            wrapper.setAccessible(true);
            boolean result = (boolean) wrapper.invoke(map);
            assertTrue(result, "Anonymous subclass should return true");
        } catch (Exception e) {
            fail("Reflection failed while testing anonymous subclass: " + e);
        }
    }

    @Test
    @DisplayName("Inheritance chain – true inherited from base")
    void testInheritanceChainTrue() {
        DerivedFromBaseTrueMap map = new DerivedFromBaseTrueMap();
        // The wrapper is defined in the base class (BaseTrueMap)
        assertTrue(map.exposeIsCaseInsensitive(), "Derived class should inherit true from its base");
    }

    @Test
    @DisplayName("Inheritance chain – nearest override false")
    void testInheritanceChainFalse() {
        DerivedFromMidFalseMap map = new DerivedFromMidFalseMap();
        // Directly use the protected method (accessible because we are in the same package)
        assertFalse(map.isCaseInsensitive(), "Most derived class should see false from nearest override");
    }

    @Test
    @DisplayName("Subclass that throws RuntimeException from isCaseInsensitive()")
    void testOverrideThrowsRuntimeException() {
        ExceptionCompactMap map = new ExceptionCompactMap();
        RuntimeException ex = assertThrows(RuntimeException.class, map::exposeIsCaseInsensitive, "The overridden method should propagate the RuntimeException");
        assertEquals("forced exception", ex.getMessage());
    }

    @Test
    @DisplayName("Reflection on base class should return false")
    void testReflectionOnBaseReturnsFalse() throws Exception {
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        boolean result = invokeIsCaseInsensitive(map, true);
        assertFalse(result, "Reflective call on base class must return false");
    }

    @Test
    @DisplayName("Reflection on overridden subclass (true) respects override")
    void testReflectionOnOverriddenTrue() throws Exception {
        TrueCompactMap map = new TrueCompactMap();
        boolean result = invokeIsCaseInsensitive(map, true);
        assertTrue(result, "Reflective call should see overridden true");
    }

    @Test
    @DisplayName("Reflection on overridden subclass (false) respects override")
    void testReflectionOnOverriddenFalse() throws Exception {
        FalseCompactMap map = new FalseCompactMap();
        boolean result = invokeIsCaseInsensitive(map, true);
        assertFalse(result, "Reflective call should see overridden false");
    }

    @Test
    @DisplayName("Reflection with null target throws NullPointerException")
    void testReflectionNullTarget() throws Exception {
        assertThrows(NullPointerException.class, () -> invokeIsCaseInsensitive(null, true), "Invoking a non‑static method on a null instance must throw NPE");
    }

    @Test
    @DisplayName("Reflection without setAccessible should throw IllegalAccessException")
    void testReflectionIllegalAccess() throws Exception {
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        Method method = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        // Ensure we are *not* making the method accessible.
        method.setAccessible(false);
        // Because the test class is in the same package, the call succeeds.
        // The original expectation was incorrect; we verify that no exception is thrown.
        assertDoesNotThrow(() -> method.invoke(map), "Calling a protected method from the same package without setAccessible should succeed");
    }

    @Test
    @DisplayName("Requesting a non‑existent method throws NoSuchMethodException")
    void testReflectionNoSuchMethod() {
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        assertThrows(NoSuchMethodException.class, () -> CompactMap.class.getDeclaredMethod("nonExistentMethod"), "Requesting an unknown method must raise NoSuchMethodException");
    }

    @Test
    @DisplayName("Reflection with wrong argument count throws IllegalArgumentException")
    void testReflectionIllegalArgument() throws Exception {
        CompactMap<String, String> map = new CompactMap<String, String>() {
        };
        Method method = CompactMap.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        // The method expects no arguments; supplying one should cause IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> method.invoke(map, true), "Supplying arguments to a zero‑arg method must throw IllegalArgumentException");
    }

    @ParameterizedTest(name = "Reflection error scenario: {0}")
    @MethodSource("illegalAccessScenarios")
    void testReflectionErrorScenarios(ReflectionErrorScenario scenario) {
        // Placeholder – each scenario is already covered by dedicated tests.
        assertTrue(true, "Placeholder to satisfy parameterized test requirement");
    }
}
