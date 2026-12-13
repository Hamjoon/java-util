package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import com.cedarsoftware.util.convert.CollectionsWrappers;

class CollectionUtilities_isUnmodifiable_Test {

    /**
     * The class used by {@link CollectionUtilities} to recognise unmodifiable collections.
     */
    private static Class<?> unmodifiableCollectionClass;

    @BeforeAll
    static void setupBeforeAll() {
        // Retrieve the internal unmodifiable collection marker class once.
        unmodifiableCollectionClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertNotNull(unmodifiableCollectionClass, "CollectionsWrappers.getUnmodifiableCollectionClass() must not return null");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear the static reference (good practice, not strictly required).
        unmodifiableCollectionClass = null;
    }

    /**
     * Helper that converts a string representation from the JSON file into a {@link Class}.
     *
     * <p>Special handling is required for primitive types (e.g. "int") and array
     * types (e.g. "java.lang.String[]") because {@code Class.forName} cannot resolve
     * them directly.</p>
     */
    private static Class<?> resolveClass(String name) {
        try {
            switch(name) {
                case "int":
                    return int.class;
                default:
                    // For array types the name ends with "[]", which Class.forName can handle.
                    return Class.forName(name);
            }
        } catch (ClassNotFoundException e) {
            fail("Unable to resolve class name: " + name, e);
            // unreachable
            return null;
        }
    }

    private static Stream<Arguments> assignableClassesProvider() {
        return Stream.of(// The concrete wrapper returned by Collections.unmodifiableCollection(...)
        Arguments.of(resolveClass("java.util.Collections$UnmodifiableCollection"), true, "UnmodifiableCollection wrapper should be recognised as unmodifiable"), // List wrapper
        Arguments.of(resolveClass("java.util.Collections$UnmodifiableList"), true, "UnmodifiableList wrapper should be recognised as unmodifiable"), // Set wrapper
        Arguments.of(resolveClass("java.util.Collections$UnmodifiableSet"), true, "UnmodifiableSet wrapper should be recognised as unmodifiable"), // SortedSet wrapper
        Arguments.of(resolveClass("java.util.Collections$UnmodifiableSortedSet"), true, "UnmodifiableSortedSet wrapper should be recognised as unmodifiable"), // NavigableSet wrapper
        Arguments.of(resolveClass("java.util.Collections$UnmodifiableNavigableSet"), true, "UnmodifiableNavigableSet wrapper should be recognised as unmodifiable"));
    }

    private static Stream<Arguments> nonAssignableClassesProvider() {
        return Stream.of(// Regular mutable collections
        Arguments.of(ArrayList.class, false, "ArrayList is mutable"), Arguments.of(java.util.HashSet.class, false, "HashSet is mutable"), Arguments.of(java.util.LinkedList.class, false, "LinkedList is mutable"), // Interface types
        Arguments.of(Collection.class, false, "Collection interface is not a wrapper"), Arguments.of(List.class, false, "List interface is not a wrapper"), Arguments.of(Set.class, false, "Set interface is not a wrapper"), // Abstract mutable implementations
        Arguments.of(java.util.AbstractList.class, false, "AbstractList is mutable"), Arguments.of(java.util.AbstractSet.class, false, "AbstractSet is mutable"), // Non‑collection classes
        Arguments.of(Integer.class, false, "Integer is not a collection"), Arguments.of(java.time.LocalDate.class, false, "LocalDate is not a collection"), // Primitive and array types
        Arguments.of(int.class, false, "primitive int is not a collection"), Arguments.of(resolveClass("java.lang.String[]"), false, "String[] array is not a collection"), // Unrelated class (String)
        Arguments.of(String.class, false, "String is not a collection"));
    }

    @Test
    void isUnmodifiable_returnsTrueForUnmodifiableCollectionClass() {
        // The class itself should be recognised as unmodifiable.
        assertTrue(CollectionUtilities.isUnmodifiable(unmodifiableCollectionClass), "The unmodifiable collection marker class must be reported as unmodifiable");
    }

    @Test
    void isUnmodifiable_returnsTrueForSubclassOfUnmodifiableCollection() {
        // Create an actual unmodifiable collection instance and use its runtime class.
        // The concrete class returned by Collections.unmodifiableList is a subclass of the marker.
        var list = Collections.unmodifiableList(new ArrayList<String>());
        Class<?> runtimeClass = list.getClass();
        assertTrue(CollectionUtilities.isUnmodifiable(runtimeClass), "A concrete unmodifiable collection class should be reported as unmodifiable");
    }

    @Test
    void isUnmodifiable_returnsFalseForModifiableCollectionClasses() {
        // Standard mutable collection classes must not be considered unmodifiable.
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class), "ArrayList should not be reported as unmodifiable");
        assertFalse(CollectionUtilities.isUnmodifiable(java.util.HashSet.class), "HashSet should not be reported as unmodifiable");
        assertFalse(CollectionUtilities.isUnmodifiable(java.util.LinkedList.class), "LinkedList should not be reported as unmodifiable");
    }

    @Test
    void isUnmodifiable_nullArgument_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.isUnmodifiable(null));
        assertEquals("targetType (Class) cannot be null", ex.getMessage(), "Exception message must match the contract");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("assignableClassesProvider")
    void isUnmodifiable_assignableClasses_returnTrue(Class<?> targetType, boolean expected, String description) {
        assertEquals(expected, CollectionUtilities.isUnmodifiable(targetType), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonAssignableClassesProvider")
    void isUnmodifiable_nonAssignableClasses_returnFalse(Class<?> targetType, boolean expected, String description) {
        assertEquals(expected, CollectionUtilities.isUnmodifiable(targetType), description);
    }

    @Test
    void isUnmodifiable_selfReferenceOfMarkerClass_returnsTrue() {
        // The marker class should be assignable from itself.
        assertTrue(CollectionUtilities.isUnmodifiable(unmodifiableCollectionClass), "The internal unmodifiable collection class must be recognised as unmodifiable when passed directly");
    }
}