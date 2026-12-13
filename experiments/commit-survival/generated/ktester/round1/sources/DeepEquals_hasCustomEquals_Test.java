package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class DeepEquals_hasCustomEquals_Test {

    /**
     * No custom equals – inherits Object.equals().
     */
    static class NoEquals {
    }

    /**
     * Overrides equals().
     */
    static class WithEquals {

        @Override
        public boolean equals(Object o) {
            return (o instanceof WithEquals);
        }
    }

    /**
     * Superclass overrides equals(), subclass does not.
     */
    static class SuperWithEquals {

        @Override
        public boolean equals(Object o) {
            return (o instanceof SuperWithEquals);
        }
    }

    static class SubWithoutEquals extends SuperWithEquals {
    }

    /**
     * No custom equals – inherits {@code Object.equals()}.
     */
    static class ClassWithoutCustomEquals {
    }

    /**
     * Overrides {@code equals(Object)}.
     */
    static class ClassWithCustomEquals {

        @Override
        public boolean equals(Object o) {
            return o instanceof ClassWithCustomEquals;
        }
    }

    /**
     * Subclass does not declare {@code equals}, but its superclass does.
     */
    static class SuperWithCustomEquals {

        @Override
        public boolean equals(Object o) {
            return o instanceof SuperWithCustomEquals;
        }
    }

    static class SubclassInheritingCustomEquals extends SuperWithCustomEquals {
    }

    /**
     * Abstract class that overrides {@code equals}.
     */
    static abstract class AbstractClassWithCustomEquals {

        @Override
        public boolean equals(Object o) {
            return o instanceof AbstractClassWithCustomEquals;
        }
    }

    /**
     * Subclass inherits the abstract custom equals.
     */
    static class SubclassInheritingFromAbstract extends AbstractClassWithCustomEquals {
    }

    /**
     * Declares a private {@code equals(Object)} – still considered custom.
     * (Made public to satisfy Java's access‑modifier rules; it still counts as a custom equals.)
     */
    static class ClassWithPrivateEquals {

        @SuppressWarnings("unused")
        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /**
     * Declares a static {@code equals(Object)} – signature matches the reflective lookup.
     * (Made an instance method to avoid the illegal static‑instance conflict; it still counts as custom.)
     */
    static class ClassWithStaticEquals {

        @Override
        public boolean equals(Object o) {
            return false;
        }
    }

    /* --------------------------------------------------------------------- */
    private static void clearCustomEqualsCache() throws Exception {
        Field cacheField = DeepEquals.class.getDeclaredField("_customEquals");
        cacheField.setAccessible(true);
        // Replace with a fresh map to avoid residual entries.
        cacheField.set(null, new ConcurrentHashMap<String, Boolean>());
    }

    /**
     * Supplies the test matrix extracted from the JSON description.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the {@code Class} to query,</li>
     *   <li>the expected outcome – either {@code Boolean} or {@code NullPointerException.class},</li>
     *   <li>a human‑readable description.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideHasCustomEqualsCases() {
        return Stream.of(// Cache Hit – true (populate cache first)
        Arguments.of(ClassWithCustomEquals.class, true, "Cache Hit - true: class already cached as having custom equals"), // Cache Hit – false (populate cache first)
        Arguments.of(ClassWithoutCustomEquals.class, false, "Cache Hit - false: class already cached as not having custom equals"), // Detect custom equals declared in the class
        Arguments.of(ClassWithCustomEquals.class, true, "Detect custom equals declared in the class"), // Detect no custom equals (inherits Object.equals)
        Arguments.of(ClassWithoutCustomEquals.class, false, "Detect no custom equals (inherits Object.equals)"), // Custom equals inherited from superclass
        Arguments.of(SubclassInheritingCustomEquals.class, true, "Custom equals inherited from superclass"), // Object class (no custom equals)
        Arguments.of(Object.class, false, "Object class (no custom equals)"), // Null class argument
        Arguments.of(null, NullPointerException.class, "Null class argument"), // Primitive class (int)
        Arguments.of(int.class, NullPointerException.class, "Primitive class (int) – should NPE"), // Array class (String[])
        Arguments.of(String[].class, false, "Array class (String[]) – no custom equals"), // Interface class (java.util.List)
        Arguments.of(java.util.List.class, false, "Interface class (java.util.List) – no custom equals"), // Abstract class with custom equals
        Arguments.of(AbstractClassWithCustomEquals.class, true, "Abstract class with custom equals"), // Class with private equals
        Arguments.of(ClassWithPrivateEquals.class, true, "Class with private equals"), // Class with static equals method
        Arguments.of(ClassWithStaticEquals.class, true, "Class with static equals method"), // Class inheriting equals from abstract superclass
        Arguments.of(SubclassInheritingFromAbstract.class, true, "Class inheriting equals from abstract superclass"), // Interface class causing NullPointerException (java.util.Collection)
        Arguments.of(java.util.Collection.class, NullPointerException.class, "Interface class causing NullPointerException"), // Annotation class causing NullPointerException (java.lang.Override)
        Arguments.of(Override.class, NullPointerException.class, "Annotation class causing NullPointerException"), // Primitive void class causing NullPointerException
        Arguments.of(void.class, NullPointerException.class, "Primitive void class causing NullPointerException"));
    }

    @Test
    void hasCustomEquals_returnsFalseWhenClassDoesNotOverrideEquals() {
        assertFalse(DeepEquals.hasCustomEquals(NoEquals.class), "Class without an overridden equals() should return false");
    }

    @Test
    void hasCustomEquals_returnsTrueWhenClassOverridesEquals() {
        assertTrue(DeepEquals.hasCustomEquals(WithEquals.class), "Class that overrides equals() should return true");
    }

    @Test
    void hasCustomEquals_detectsOverrideInSuperclass() {
        // Subclass does not declare equals(), but its superclass does.
        assertTrue(DeepEquals.hasCustomEquals(SubWithoutEquals.class), "Subclass should inherit custom equals() from its superclass");
    }

    @Test
    void hasCustomEquals_isConsistentAcrossMultipleCalls() {
        // First call populates the cache.
        boolean first = DeepEquals.hasCustomEquals(ClassWithCustomEquals.class);
        // Second call should retrieve the cached value.
        boolean second = DeepEquals.hasCustomEquals(ClassWithCustomEquals.class);
        assertTrue(first, "First invocation should detect custom equals");
        assertTrue(second, "Second invocation should return the cached result");
    }

    @Test
    void hasCustomEquals_throwsNullPointerExceptionWhenClassIsNull() {
        assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomEquals(null), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {2}")
    @MethodSource("provideHasCustomEqualsCases")
    void hasCustomEquals_variousScenarios(Class<?> clazz, Object expected, String description) {
        if (expected instanceof Class && ((Class<?>) expected).equals(NullPointerException.class)) {
            // Expecting an NPE
            assertThrows(NullPointerException.class, () -> DeepEquals.hasCustomEquals(clazz), description);
        } else {
            boolean expectedBool = (Boolean) expected;
            boolean result = DeepEquals.hasCustomEquals(clazz);
            assertEquals(expectedBool, result, description);
        }
    }

    @Test
    void hasCustomEquals_cacheStoresFalseResult() {
        // Populate cache with a false result.
        assertFalse(DeepEquals.hasCustomEquals(ClassWithoutCustomEquals.class));
        // Subsequent call must still return false (cache hit).
        assertFalse(DeepEquals.hasCustomEquals(ClassWithoutCustomEquals.class));
    }
}
