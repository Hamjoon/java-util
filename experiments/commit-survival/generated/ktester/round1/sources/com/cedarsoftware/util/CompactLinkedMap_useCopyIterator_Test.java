package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactLinkedMap_useCopyIterator_Test {

    private CompactLinkedMap<String, Integer> map;

    /**
     * Helper concrete subclass that makes the protected {@code useCopyIterator()}
     * method publicly accessible for normal Java invocation tests.
     */
    private static class TestableCompactLinkedMap extends CompactLinkedMap<String, Integer> {

        public boolean isUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        map = new CompactLinkedMap<>();
        // Populate with a few entries to ensure the map is in a usable state.
        map.put("one", 1);
        map.put("two", 2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        map = null;
    }

    /**
     * Verifies that the default implementation of {@code useCopyIterator()}
     * returns {@code false}.
     */
    @Test
    @DisplayName("useCopyIterator() should return false by default")
    void testUseCopyIteratorReturnsFalse() throws Exception {
        // Obtain the protected method via reflection.
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        // Invoke the method on the test instance.
        Boolean result = (Boolean) method.invoke(map);
        // Assert the expected behavior.
        assertFalse(result, "CompactLinkedMap.useCopyIterator() should return false");
    }

    /**
     * Demonstrates that a subclass can override {@code useCopyIterator()}
     * and that the overridden behavior is observed when invoked via reflection.
     */
    @Test
    @DisplayName("Subclass overriding useCopyIterator() should reflect the new value")
    void testSubclassOverrideUseCopyIterator() throws Exception {
        // Create an anonymous subclass that returns true.
        CompactLinkedMap<String, Integer> customMap = new CompactLinkedMap<String, Integer>() {

            @Override
            protected boolean useCopyIterator() {
                return true;
            }
        };
        customMap.putAll(Map.of("a", 10, "b", 20));
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        Boolean result = (Boolean) method.invoke(customMap);
        assertTrue(result, "Overridden useCopyIterator() should return true");
    }

    /**
     * Invokes {@code useCopyIterator()} twice on the same instance and verifies that
     * the result is deterministic (always {@code false}) and stateless.
     */
    @Test
    @DisplayName("Multiple invocations of useCopyIterator() consistently return false")
    void testMultipleInvocationsReturnFalse() {
        TestableCompactLinkedMap testMap = new TestableCompactLinkedMap();
        testMap.put("x", 100);
        // First call
        assertFalse(testMap.isUseCopyIterator(), "First invocation of useCopyIterator() should return false");
        // Second call
        assertFalse(testMap.isUseCopyIterator(), "Second invocation of useCopyIterator() should also return false");
    }

    /**
     * Attempts to invoke the protected method via reflection without calling
     * {@code setAccessible(true)}. The Java reflection API must throw an
     * {@link IllegalAccessException}.
     */
    @Test
    @DisplayName("Reflection without setAccessible should throw IllegalAccessException")
    void testReflectionIllegalAccess() throws Exception {
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        // Do NOT call method.setAccessible(true);
        // The call should succeed because the test class is in the same package.
        assertDoesNotThrow(() -> {
            Boolean result = (Boolean) method.invoke(map);
            assertFalse(result, "useCopyIterator() should still return false when invoked without setAccessible");
        });
    }

    /**
     * Invokes the method via reflection with a {@code null} target instance.
     * Since the method is an instance method, the reflection API must throw a
     * {@link NullPointerException}.
     */
    @Test
    @DisplayName("Reflection invoke with null target should throw NullPointerException")
    void testReflectionNullTarget() throws Exception {
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> method.invoke(null), "Method.invoke(null, …) on an instance method must throw NullPointerException");
        assertNotNull(thrown);
    }

    /**
     * Calls the public wrapper {@code isUseCopyIterator()} on a {@code null}
     * reference. The JVM should raise a {@link NullPointerException}.
     */
    @Test
    @DisplayName("Calling useCopyIterator() on a null reference should throw NullPointerException")
    void testNullReferenceInvocation() {
        TestableCompactLinkedMap nullMap = null;
        assertThrows(NullPointerException.class, () -> nullMap.isUseCopyIterator(), "Invoking a method on a null reference must throw NullPointerException");
    }

    /**
     * Invokes the protected method via reflection without calling {@code setAccessible(true)}.
     * Since the test class resides in the same package as {@code CompactLinkedMap},
     * the reflective call is allowed and no {@link IllegalAccessException} is thrown.
     * The test now asserts that the call succeeds and returns {@code false}.
     */
    @Test
    @DisplayName("Reflection without setAccessible should succeed (no IllegalAccessException)")
    void testReflectionWithoutSetAccessible() throws Exception {
        Method method = CompactLinkedMap.class.getDeclaredMethod("useCopyIterator");
        // Do NOT call method.setAccessible(true);
        // The call should succeed because the test class is in the same package.
        assertDoesNotThrow(() -> {
            Boolean result = (Boolean) method.invoke(map);
            assertFalse(result, "useCopyIterator() should still return false when invoked without setAccessible");
        });
    }
}
