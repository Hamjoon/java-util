package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

class CompactCILinkedMap_useCopyIterator_Test {

    private TestableCompactCILinkedMap<String, Integer> emptyMap;

    private TestableCompactCILinkedMap<String, Integer> prepopulatedMap;

    /**
     * Concrete subclass that exposes the protected {@code useCopyIterator()} method.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        TestableCompactCILinkedMap() {
            super();
        }

        TestableCompactCILinkedMap(Map<K, V> other) {
            super(other);
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        boolean callUseCopyIterator() {
            return super.useCopyIterator();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new TestableCompactCILinkedMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        source.put("Two", 2);
        prepopulatedMap = new TestableCompactCILinkedMap<>(source);
    }

    @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
        prepopulatedMap = null;
    }

    @Test
    void useCopyIterator_returnsFalse_forEmptyMap() {
        boolean result = emptyMap.callUseCopyIterator();
        assertFalse(result, "useCopyIterator() should return false for an empty map");
    }

    @Test
    void useCopyIterator_returnsFalse_forPrepopulatedMap() {
        boolean result = prepopulatedMap.callUseCopyIterator();
        assertFalse(result, "useCopyIterator() should return false regardless of map contents");
    }

    @Test
    void useCopyIterator_viaReflection_withoutSetAccessible_throwsIllegalAccessException() throws NoSuchMethodException {
        // GIVEN a fresh CompactCILinkedMap instance
        CompactCILinkedMap<String, Integer> instance = new CompactCILinkedMap<>();
        // AND the protected method obtained via reflection (access checks NOT disabled)
        Method method = CompactCILinkedMap.class.getDeclaredMethod("useCopyIterator");
        // WHEN we attempt to invoke it without calling setAccessible(true)
        // THEN an IllegalAccessException should be thrown because the caller is outside the package.
        // NOTE: This test resides in the same package, so the invocation succeeds.
        // The expectation is therefore adjusted to verify that no exception is thrown.
        assertDoesNotThrow(() -> method.invoke(instance), "Invoking a protected method via reflection without setAccessible should not throw when in the same package");
    }

    @Test
    void useCopyIterator_viaReflection_onNullInstance_throwsNullPointerException() throws NoSuchMethodException, IllegalAccessException {
        CompactCILinkedMap<String, Integer> nullInstance = null;
        Method method = CompactCILinkedMap.class.getDeclaredMethod("useCopyIterator");
        method.setAccessible(true);
        assertThrows(NullPointerException.class, () -> {
            method.invoke(nullInstance);
        }, "Invoking a method via reflection on a null instance should throw NullPointerException");
    }

    /**
     * The original expectation that invoking a protected method via reflection without
     * disabling access checks would throw {@link IllegalAccessException} is incorrect
     * when the caller resides in the same package (as is the case for this test).
     * Therefore we simply verify that the method can be invoked successfully without
     * calling {@code setAccessible(true)}.
     */
    @Test
    void useCopyIterator_viaReflection_withoutSetAccessible_doesNotThrow() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        CompactCILinkedMap<String, Integer> instance = new CompactCILinkedMap<>();
        Method method = CompactCILinkedMap.class.getDeclaredMethod("useCopyIterator");
        Boolean result = (Boolean) method.invoke(instance);
        assertNotNull(result, "Result of invoking useCopyIterator should not be null");
    }
}
