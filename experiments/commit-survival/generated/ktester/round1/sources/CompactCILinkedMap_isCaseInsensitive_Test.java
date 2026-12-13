package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;

class CompactCILinkedMap_isCaseInsensitive_Test {

    /**
     * Instance of the concrete test subclass.
     */
    private TestableCompactCILinkedMap<String, Integer> map;

    /**
     * Simple subclass that makes the protected method public for the test.
     */
    private static class TestableCompactCILinkedMap<K, V> extends CompactCILinkedMap<K, V> {

        /**
         * Expose the protected method as public.
         */
        @Override
        public boolean isCaseInsensitive() {
            return super.isCaseInsensitive();
        }

        /**
         * Helper that calls {@code super.isCaseInsensitive()} from a subclass that
         * overrides the method.  Used in the “anonymous subclass” test.
         */
        public boolean callSuperIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        map = new TestableCompactCILinkedMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        map = null;
    }

    @Test
    @DisplayName("isCaseInsensitive() should always return true")
    void testIsCaseInsensitiveReturnsTrue() {
        // GIVEN – a freshly created CompactCILinkedMap (via the testable subclass)
        // WHEN
        boolean result = map.isCaseInsensitive();
        // THEN
        assertTrue(result, "CompactCILinkedMap.isCaseInsensitive() must return true");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    @DisplayName("Empty CompactCILinkedMap<Integer,String> returns true")
    void testIsCaseInsensitiveWithDifferentGenerics() {
        // GIVEN a map with different type parameters
        TestableCompactCILinkedMap<Integer, String> intStringMap = new TestableCompactCILinkedMap<>();
        // WHEN
        boolean result = intStringMap.isCaseInsensitive();
        // THEN
        assertTrue(result, "Even with different generics the method must return true");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    @DisplayName("CompactCILinkedMap with entries still returns true")
    void testIsCaseInsensitiveAfterAddingEntries() {
        // GIVEN a map with several key/value pairs
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        // WHEN
        boolean result = map.isCaseInsensitive();
        // THEN
        assertTrue(result, "Method must stay true after entries are added");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    @DisplayName("Reflection access to isCaseInsensitive() returns true")
    void testIsCaseInsensitiveViaReflection() throws Exception {
        // Obtain the protected method from the concrete class
        Method method = CompactCILinkedMap.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        // Invoke on the test instance
        boolean result = (boolean) method.invoke(map);
        assertTrue(result, "Reflection call must return true");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    @DisplayName("Base implementation via super reference returns true even if overridden")
    void testSuperImplementationInAnonymousSubclass()throws Exception {
        // Anonymous subclass that overrides isCaseInsensitive() to return false.
        // Explicit generic arguments are required (no diamond) so that we can
        // declare additional public methods.
        CompactCILinkedMap<String, Integer> anon = new CompactCILinkedMap<String, Integer>() {

            @Override
            protected boolean isCaseInsensitive() {
                // intentional deviation
                return false;
            }

            // Expose a public method that delegates to the super implementation
            public boolean callSuperIsCaseInsensitive() {
                return super.isCaseInsensitive();
            }
        };
        // The overridden version returns false
        assertFalse(((CompactCILinkedMap<?, ?>) anon).isCaseInsensitive(), "Overridden method should return false");
        // The super implementation must still return true – invoke via reflection
        Method superMethod = anon.getClass().getDeclaredMethod("callSuperIsCaseInsensitive");
        superMethod.setAccessible(true);
        boolean superResult = (boolean) superMethod.invoke(anon);
        assertTrue(superResult, "Super implementation must return true");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @Test
    @DisplayName("Calling isCaseInsensitive() via CompactMap reference returns true")
    void testPolymorphicBehaviorThroughSuperclassReference() throws Exception {
        // Assign to a variable of the superclass type
        // map is a CompactCILinkedMap
        CompactMap<String, Integer> superRef = map;
        // Use reflection to bypass protected visibility on the superclass reference
        Method method = CompactCILinkedMap.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(superRef);
        assertTrue(result, "Polymorphic call through CompactMap must return true");
    }

    /**
     * --------------------------------------------------------------------- *
     */
    @ParameterizedTest(name = "Invocation #{index} of isCaseInsensitive() returns true")
    @ValueSource(ints = { 1, 2, 3, 4, 5 })
    @DisplayName("Repeated calls to isCaseInsensitive() always return true")
    void testRepeatedCallsAlwaysTrue(int iteration) {
        assertTrue(map.isCaseInsensitive(), "Iteration " + iteration + ": method must consistently return true");
    }
}