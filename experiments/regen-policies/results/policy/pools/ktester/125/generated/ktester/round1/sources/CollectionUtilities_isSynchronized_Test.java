package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_isSynchronized_Test {

    /**
     * Supplies the class names and expected outcomes for {@link #testIsSynchronized_VariousClasses}.
     *
     * @return a stream of arguments: (class name, expected boolean)
     */
    private static Stream<Arguments> provideIsSynchronizedCases() {
        return Stream.of(// Positive – synchronized collection wrappers
        Arguments.of("java.util.Collections$SynchronizedCollection", true), Arguments.of("java.util.Collections$SynchronizedList", true), Arguments.of("java.util.Collections$SynchronizedSet", true), Arguments.of("java.util.Collections$SynchronizedSortedSet", true), Arguments.of("java.util.Collections$SynchronizedNavigableSet", true), Arguments.of("java.util.Collections$SynchronizedRandomAccessList", true), // Negative – regular collections or non‑collection types
        Arguments.of("java.util.ArrayList", false), Arguments.of("java.util.LinkedHashSet", false), // not a Collection
        Arguments.of("java.util.Collections$SynchronizedMap", false), Arguments.of("java.util.HashSet", false), Arguments.of("java.util.TreeSet", false), // interface, not a synchronized impl
        Arguments.of("java.util.Collection", false), // unrelated class
        Arguments.of("java.lang.Object", false));
    }

    @Test
    @DisplayName("isSynchronized returns true for a synchronized collection class")
    void testIsSynchronized_WithSynchronizedCollectionClass_ReturnsTrue() {
        // GIVEN: a synchronized List instance
        List<Integer> syncList = Collections.synchronizedList(new ArrayList<>());
        Class<?> syncClass = syncList.getClass();
        // WHEN
        boolean result = CollectionUtilities.isSynchronized(syncClass);
        // THEN
        assertTrue(result, "The synchronized collection class should be recognised as synchronized");
    }

    @Test
    @DisplayName("isSynchronized returns false for a regular (non‑synchronized) collection class")
    void testIsSynchronized_WithRegularCollectionClass_ReturnsFalse() {
        // GIVEN: a normal List class (ArrayList) and a normal Set class (HashSet)
        Class<?> arrayListClass = ArrayList.class;
        Class<?> hashSetClass = HashSet.class;
        // WHEN / THEN
        assertFalse(CollectionUtilities.isSynchronized(arrayListClass), "ArrayList is not a synchronized collection");
        assertFalse(CollectionUtilities.isSynchronized(hashSetClass), "HashSet is not a synchronized collection");
    }

    @Test
    @DisplayName("isSynchronized throws NPE when targetType is null")
    void testIsSynchronized_WithNullArgument_ThrowsNPE() {
        // GIVEN
        Class<?> nullClass = null;
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.isSynchronized(nullClass));
        assertEquals("targetType (Class) cannot be null", ex.getMessage(), "Exception message should match the contract");
    }

    /**
     * Parameterized test that validates a wide range of class names against the expected
     * synchronized‑collection detection result.
     *
     * @param className fully‑qualified name of the class to test
     * @param expected  the expected boolean result from {@code isSynchronized}
     */
    @ParameterizedTest(name = "[{index}] isSynchronized({0}) = {1}")
    @MethodSource("provideIsSynchronizedCases")
    @DisplayName("isSynchronized correctly identifies synchronized vs. non‑synchronized classes")
    void testIsSynchronized_VariousClasses(String className, boolean expected) throws Exception {
        // Load the class by name – all target classes are present in the JDK.
        Class<?> targetClass = Class.forName(className);
        // Execute the method under test.
        boolean actual = CollectionUtilities.isSynchronized(targetClass);
        // Verify the outcome matches the expectation.
        assertEquals(expected, actual, () -> "Unexpected isSynchronized result for class " + className);
    }
}
