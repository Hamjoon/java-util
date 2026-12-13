package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import com.cedarsoftware.util.convert.CollectionsWrappers;

class CollectionUtilities_isSynchronized_Test {

    /**
     * The class that the utility treats as the “synchronized collection” marker.
     */
    private static Class<?> syncMarkerClass;

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain the class used by CollectionUtilities to recognise synchronized collections.
        // This is the same value that the static field `synchronizedCollectionClass` was
        // initialised with inside CollectionUtilities.
        syncMarkerClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertNotNull(syncMarkerClass, "CollectionsWrappers.getSynchronizedCollectionClass() must not return null for the tests to be meaningful.");
    }

    private static Stream<Arguments> assignableProvider() {
        return Stream.of(// Exact synchronized collection wrapper
        arguments("java.util.Collections$SynchronizedCollection", true), // Sub‑class wrappers for List, Set, etc.
        arguments("java.util.Collections$SynchronizedList", true), arguments("java.util.Collections$SynchronizedSet", true), // Non‑assignable cases
        arguments("java.util.ArrayList", false), arguments("java.util.Collections$UnmodifiableList", false), arguments("java.lang.String", false));
    }

    @Test
    @DisplayName("isSynchronized(null) should throw NullPointerException with correct message")
    void isSynchronized_nullArgument_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.isSynchronized(null));
        assertEquals("targetType (Class) cannot be null", ex.getMessage());
    }

    @Test
    @DisplayName("isSynchronized returns true for the synchronized collection marker class")
    void isSynchronized_syncMarkerClass_returnsTrue() {
        assertTrue(CollectionUtilities.isSynchronized(syncMarkerClass), "The marker class returned by CollectionsWrappers must be recognised as synchronized.");
    }

    @Test
    @DisplayName("isSynchronized returns false for a regular collection class")
    void isSynchronized_regularClass_returnsFalse() {
        // Choose a few typical collection implementations that are *not* the synchronized marker.
        Class<?>[] nonSyncClasses = { java.util.ArrayList.class, java.util.HashSet.class, java.util.LinkedHashSet.class, java.util.TreeSet.class, // Vector is synchronized but does NOT extend the wrapper class.
        java.util.Vector.class };
        for (Class<?> clazz : nonSyncClasses) {
            assertFalse(CollectionUtilities.isSynchronized(clazz), "Class " + clazz.getName() + " should not be reported as synchronized.");
        }
    }

    @ParameterizedTest(name = "[{index}] {0} → expected {1}")
    @MethodSource("assignableProvider")
    @DisplayName("isSynchronized returns true for classes assignable to the synchronized wrapper")
    void isSynchronized_assignableClasses(String className, boolean expected) throws Exception {
        // The wrapper classes inside java.util.Collections are package‑private, so we obtain them via reflection.
        Class<?> clazz = Class.forName(className);
        assertEquals(expected, CollectionUtilities.isSynchronized(clazz), "Class " + className + " should yield " + expected);
    }

    @Test
    @DisplayName("isSynchronized throws NullPointerException when internal synchronizedCollectionClass field is null")
    void isSynchronized_internalNullField_throwsNPE() throws Exception {
        // Access the private static final field via reflection.
        Field field = CollectionUtilities.class.getDeclaredField("synchronizedCollectionClass");
        field.setAccessible(true);
        // Preserve the original value so we can restore it after the test.
        Object originalValue = field.get(null);
        try {
            // Force the field to null.
            field.set(null, null);
            // Now invoke the method with a non‑null argument; it should NPE because the
            // internal field is null and we attempt to call isAssignableFrom on it.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> CollectionUtilities.isSynchronized(ArrayList.class));
            // The NPE thrown by the reflective call does not have a specific message.
            assertNull(npe.getMessage(), "When the internal marker field is null, the NPE should have no message.");
        } finally {
            // Restore the original field value to avoid side‑effects on other tests.
            field.set(null, originalValue);
        }
    }
}