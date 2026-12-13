package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class CompactCIHashSet_isCaseInsensitive_Test {

    private TestableCompactCIHashSet<String> setUnderTest;

    /**
     * Concrete subclass that exposes the protected method as public for testing.
     */
    private static class TestableCompactCIHashSet<E> extends CompactCIHashSet<E> {

        @Override
        public boolean isCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    /**
     * Subclass that overrides the method to return {@code false}.
     */
    private static class OverrideCompactCIHashSet<E> extends CompactCIHashSet<E> {

        @Override
        public boolean isCaseInsensitive() {
            return false;
        }

        /**
         * Expose the overridden method for the test.
         */
        public boolean exposeIsCaseInsensitive() {
            // Call the (potentially overridden) method – this will invoke the
            // OverrideCompactCIHashSet implementation that returns false.
            return isCaseInsensitive();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        setUnderTest = new TestableCompactCIHashSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        setUnderTest = null;
    }

    @Test
    void shouldReturnTrueForIsCaseInsensitive() {
        // GIVEN – the set instance is already created in @BeforeEach
        // WHEN
        boolean result = setUnderTest.isCaseInsensitive();
        // THEN
        assertTrue(result, "CompactCIHashSet.isCaseInsensitive() should always return true");
    }

    /**
     * Direct invocation via reflection on a plain {@link CompactCIHashSet} instance.
     * Demonstrates that the protected method can be accessed reflectively and still returns {@code true}.
     */
    @Test
    void shouldReturnTrueWhenInvokedReflectively() throws Exception {
        // GIVEN
        CompactCIHashSet<String> rawInstance = new CompactCIHashSet<>();
        // WHEN – use reflection to call the protected method
        Method method = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
        method.setAccessible(true);
        boolean result = (boolean) method.invoke(rawInstance);
        // THEN
        assertTrue(result, "Reflective call to isCaseInsensitive() should return true");
    }

    /**
     * Subclass that does not override {@code isCaseInsensitive()} inherits the base behaviour.
     */
    @Test
    void subclassWithoutOverrideShouldInheritTrue() {
        // GIVEN – TestableCompactCIHashSet already inherits the implementation
        // WHEN
        boolean result = setUnderTest.isCaseInsensitive();
        // THEN
        assertTrue(result, "Subclass without override should inherit true from CompactCIHashSet");
    }

    /**
     * Subclass that overrides {@code isCaseInsensitive()} to return {@code false}.
     * Confirms that the method is indeed overridable.
     */
    @Test
    void subclassWithOverrideShouldReturnFalse() {
        // GIVEN
        OverrideCompactCIHashSet<String> overridden = new OverrideCompactCIHashSet<>();
        // WHEN
        boolean result = overridden.exposeIsCaseInsensitive();
        // THEN
        assertFalse(result, "Overridden subclass should return false from isCaseInsensitive()");
    }
}
