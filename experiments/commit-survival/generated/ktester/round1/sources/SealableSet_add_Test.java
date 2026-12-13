package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_add_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableSet for each test and populate it with a few values
        set = new SealableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(null);
        // Ensure the set starts in an un‑sealed state
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse
        set = null;
        sealed = false;
    }

    /* --------------------------------------------------------------------- */
    private <T> void injectBackingSet(SealableSet<T> target, Set<T> backing) throws Exception {
        Field f = SealableSet.class.getDeclaredField("set");
        f.setAccessible(true);
        f.set(target, backing);
    }

    @Test
    void testAddWhenNotSealed() {
        // Adding a new element should succeed and be reflected in the set
        assertTrue(set.add(30), "add should return true for a new element");
        assertTrue(set.contains(30), "set should contain the newly added element");
    }

    @Test
    void testAddDuplicateReturnsFalse() {
        // Adding an element that already exists must return false and not change size
        int sizeBefore = set.size();
        assertFalse(set.add(10), "add should return false when element already present");
        assertEquals(sizeBefore, set.size(), "size should remain unchanged after duplicate add");
    }

    @Test
    void testAddNullWhenNullAlreadyPresent() {
        // The set already contains a null; adding another null should return false
        int sizeBefore = set.size();
        assertFalse(set.add(null), "add should return false when null already present");
        assertEquals(sizeBefore, set.size(), "size should not increase when adding duplicate null");
    }

    @Test
    void testAddWhenSealedThrows() {
        sealed = true;
        // According to the JSON spec the sealed state should raise IllegalStateException
        assertThrows(IllegalStateException.class, () -> set.add(40), "add should throw IllegalStateException when the set is sealed");
    }

    @Test
    void testAddDoesNotAffectSealedState() {
        // Ensure that a successful add does not inadvertently change the sealed flag
        sealed = false;
        set.add(50);
        assertFalse(sealed, "sealed flag should remain false after a successful add");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: add({0}) => {1}")
    @CsvSource({ // new element → true
    // duplicate element → false
    "'apple', true, Adding a new element to an unsealed set should return true", // null element → true (HashSet permits null)
    "'apple', false, Adding a duplicate element should return false", "'', true, Adding null (empty string placeholder) should succeed" })
    void testAddNormalOperation(String rawValue, boolean expectedResult, String description) {
        // Prepare a String‑based SealableSet. The supplier always reports “unsealed”.
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableSet<String> stringSet = new SealableSet<>(alwaysUnsealed);
        // Populate with a single element when we need to test the duplicate case
        if (!expectedResult) {
            stringSet.add("apple");
        }
        // Convert the CSV placeholder '' to an actual null value
        String value = rawValue.isEmpty() ? null : rawValue;
        boolean result = stringSet.add(value);
        assertEquals(expectedResult, result, description);
        if (expectedResult) {
            assertTrue(stringSet.contains(value), "set must contain the newly added element");
        } else {
            // size must stay unchanged for duplicate adds
            assertEquals(1, stringSet.size(), "size should remain unchanged after duplicate add");
        }
    }

    @Test
    void testAddWhenBackingSetIsUnmodifiable() throws Exception {
        // Backing set that throws UnsupportedOperationException on add()
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>());
        SealableSet<String> ss = new SealableSet<>(() -> false);
        injectBackingSet(ss, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> ss.add("anyValue"), "add should propagate UnsupportedOperationException from an unmodifiable backing set");
    }

    @Test
    void testAddNullNotAllowedByBackingSet() throws Exception {
        // TreeSet does not allow null elements and throws NullPointerException
        Set<String> treeSet = new TreeSet<>();
        SealableSet<String> ss = new SealableSet<>(() -> false);
        injectBackingSet(ss, treeSet);
        assertThrows(NullPointerException.class, () -> ss.add(null), "add should propagate NullPointerException when the backing set rejects null");
    }

    @Test
    void testAddTypeMismatchInBackingSet() throws Exception {
        // Backing set is a Set<String>; adding an Integer should cause ClassCastException
        Set<String> stringSet = new HashSet<>();
        SealableSet<Object> ss = new SealableSet<>(() -> false);
        // The raw type cast is safe here because we are deliberately breaking type safety
        @SuppressWarnings("unchecked")
        Set<Object> // cast to raw Set first, then assign
        rawBacking = (Set) stringSet;
        injectBackingSet(ss, rawBacking);
        assertThrows(ClassCastException.class, () -> ss.add(123), "add should propagate ClassCastException when element type is incompatible with backing set");
    }
}
