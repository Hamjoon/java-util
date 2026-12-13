package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_isUnmodifiable_Test {

    private static Stream<Arguments> assignableTypeProvider() {
        return Stream.of(// Assignable Type group
        Arguments.of("java.util.Collections$UnmodifiableList", true, "UnmodifiableList should be recognized as unmodifiable."), Arguments.of("java.util.Collections$UnmodifiableSet", true, "UnmodifiableSet should be recognized as unmodifiable."), // Other Unmodifiable Wrappers group
        Arguments.of("java.util.Collections$UnmodifiableSortedSet", true, "UnmodifiableSortedSet should be recognized as unmodifiable."), Arguments.of("java.util.Collections$UnmodifiableNavigableSet", true, "UnmodifiableNavigableSet should be recognized as unmodifiable."), Arguments.of("java.util.Collections$UnmodifiableCollection", true, "Base UnmodifiableCollection should be recognized as unmodifiable."));
    }

    private static Stream<Arguments> nonAssignableTypeProvider() {
        return Stream.of(// Non‑Assignable Type group
        Arguments.of("java.util.ArrayList", false, "ArrayList is mutable and should not be reported as unmodifiable."), Arguments.of("java.util.HashSet", false, "HashSet is mutable and should not be reported as unmodifiable."), Arguments.of("java.lang.String", false, "String is not a collection and should return false."), // Interface Types group
        Arguments.of("java.util.Collection", false, "Collection interface is not a concrete unmodifiable wrapper."), Arguments.of("java.util.List", false, "List interface is not assignable from the unmodifiable wrapper."), // Abstract Collection Types group
        Arguments.of("java.util.AbstractList", false, "AbstractList is mutable and should not be considered unmodifiable."), Arguments.of("java.util.AbstractSet", false, "AbstractSet is mutable and should not be considered unmodifiable."), // Non‑Collection Types group
        Arguments.of("java.util.Collections$UnmodifiableMap", false, "UnmodifiableMap is not a Collection; should return false."), Arguments.of("java.lang.Integer", false, "Integer is unrelated to collections; should return false."), // Edge Cases – Empty Collections group
        Arguments.of("java.util.Collections$EmptyList", false, "EmptyList is immutable but not a subclass of the unmodifiable wrapper."), Arguments.of("java.util.Collections$EmptySet", false, "EmptySet is immutable but not a subclass of the unmodifiable wrapper."));
    }

    /* --------------------------------------------------------------
     *  Helper method to load a class by its fully‑qualified name.
     * -------------------------------------------------------------- */
    private static Class<?> loadClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException e) {
            // Fail fast – if the internal JDK class cannot be loaded the test suite is mis‑configured.
            throw new IllegalArgumentException("Unable to load class: " + className, e);
        }
    }

    /**
     * Verify that a class that represents an unmodifiable collection
     * (as returned by {@code Collections.unmodifiableList(...)} )
     * is recognized as unmodifiable.
     */
    @Test
    void shouldReturnTrueForUnmodifiableCollectionClass() {
        // Given: an unmodifiable List class
        List<Integer> mutable = new ArrayList<>();
        List<Integer> unmodifiable = Collections.unmodifiableList(mutable);
        Class<?> unmodifiableClass = unmodifiable.getClass();
        // When
        boolean result = CollectionUtilities.isUnmodifiable(unmodifiableClass);
        // Then
        assertTrue(result, "The unmodifiable collection class should be reported as unmodifiable");
    }

    /**
     * Verify that a regular mutable collection class is not reported as unmodifiable.
     */
    @Test
    void shouldReturnFalseForMutableCollectionClass() {
        // Given: a mutable collection class
        Class<?> mutableClass = ArrayList.class;
        // When
        boolean result = CollectionUtilities.isUnmodifiable(mutableClass);
        // Then
        assertFalse(result, "A mutable collection class should not be reported as unmodifiable");
    }

    /**
     * Verify that passing {@code null} throws a {@link NullPointerException}
     * with the expected message.
     */
    @Test
    void shouldThrowNPEWhenTargetTypeIsNull() {
        // Given
        Class<?> nullClass = null;
        // When / Then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.isUnmodifiable(nullClass));
        assertEquals("targetType (Class) cannot be null", ex.getMessage());
    }

    /**
     * Positive cases where the supplied class is a known unmodifiable collection wrapper.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("assignableTypeProvider")
    void shouldReturnTrueForAssignableUnmodifiableTypes(String className, boolean expected, String description) {
        Class<?> target = loadClass(className);
        boolean result = CollectionUtilities.isUnmodifiable(target);
        assertEquals(expected, result, description);
    }

    /**
     * Negative cases where the supplied class is not assignable to the internal
     * unmodifiable collection base class.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonAssignableTypeProvider")
    void shouldReturnFalseForNonAssignableTypes(String className, boolean expected, String description) {
        Class<?> target = loadClass(className);
        boolean result = CollectionUtilities.isUnmodifiable(target);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Additional sanity check using a real unmodifiable instance.
     * -------------------------------------------------------------- */
    @Test
    void shouldReturnTrueForRuntimeUnmodifiableInstance() {
        // Given: a real unmodifiable List created via Collections.unmodifiableList(...)
        List<Integer> mutable = new ArrayList<>();
        List<Integer> unmodifiable = Collections.unmodifiableList(mutable);
        Class<?> unmodifiableClass = unmodifiable.getClass();
        // When
        boolean result = CollectionUtilities.isUnmodifiable(unmodifiableClass);
        // Then
        assertTrue(result, "The runtime unmodifiable List class should be reported as unmodifiable");
    }

    @Test
    void shouldReturnFalseForStandardMutableClass() {
        // Given: a standard mutable collection class
        Class<?> mutableClass = ArrayList.class;
        // When
        boolean result = CollectionUtilities.isUnmodifiable(mutableClass);
        // Then
        assertFalse(result, "A mutable collection class should not be reported as unmodifiable");
    }
}
