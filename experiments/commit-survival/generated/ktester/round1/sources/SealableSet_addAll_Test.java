package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableSet_addAll_Test {

    /**
     * The SealableSet under test
     */
    private SealableSet<Integer> set;

    /**
     * Controls the sealed state supplied to the SealableSet
     */
    private volatile boolean sealed = false;

    /**
     * Supplier used by the SealableSet to query the sealed flag
     */
    private final Supplier<Boolean> sealedSupplier = () -> sealed;

    /**
     * Common test data
     */
    private static final List<Integer> INITIAL_ELEMENTS = Arrays.asList(10, 20, null);

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableSet for each test and populate it with the baseline data
        set = new SealableSet<>(sealedSupplier);
        INITIAL_ELEMENTS.forEach(set::add);
        // Ensure the set starts in the un‑sealed state
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag so that a failure in one test does not affect the next
        sealed = false;
    }

    /* Helper to replace the private backing set via reflection               */
    private static <T> void setBackingSet(SealableSet<T> sealableSet, Set<T> newBacking) {
        try {
            Field f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(sealableSet, newBacking);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// ["a","b","c"] – new elements -> true
        Arguments.of(Arrays.asList("a", "b", "c"), true), // [] – empty collection -> false
        Arguments.of(Collections.emptyList(), false), // ["x"] – element already present ("existing")? Actually JSON expects false because already present.
        // We'll set up set with "x" beforehand.
        Arguments.of(Arrays.asList("x"), false), // null -> NullPointerException
        Arguments.of(null, NullPointerException.class));
    }

    private static Stream<Arguments> sealedSetProvider() {
        return Stream.of(Arguments.of(Arrays.asList("new"), IllegalStateException.class), Arguments.of(Collections.emptyList(), IllegalStateException.class));
    }

    private static Stream<Arguments> mixedElementsProvider() {
        return Stream.of(Arguments.of(Arrays.asList("existing", "new1", "new2"), true), // duplicate "existing2" is new
        Arguments.of(Arrays.asList("existing", "existing2"), true));
    }

    private static Stream<Arguments> duplicatesProvider() {
        return Stream.of(Arguments.of(Arrays.asList("dup", "dup", "unique"), true), // "a" already present? we need to add it first
        Arguments.of(Arrays.asList("a", "a", "a"), false));
    }

    private static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of(Collections.singletonList(null), true), Arguments.of(Arrays.asList(1, null), true));
    }

    @Test
    void testAddAllAddsNewElements() {
        // GIVEN
        Collection<Integer> toAdd = Arrays.asList(30, 40);
        // WHEN
        boolean changed = set.addAll(toAdd);
        // THEN
        assertTrue(changed, "addAll should report that the set changed");
        assertTrue(set.containsAll(toAdd), "All newly added elements must be present");
        assertEquals(INITIAL_ELEMENTS.size() + toAdd.size(), set.size(), "Set size must reflect the newly added elements");
    }

    @Test
    void testAddAllNoChangeReturnsFalse() {
        // GIVEN – a collection that only contains elements already present in the set
        Collection<Integer> alreadyPresent = Arrays.asList(10, null, 20);
        // WHEN
        boolean changed = set.addAll(alreadyPresent);
        // THEN
        assertFalse(changed, "addAll should return false when no new elements are added");
        assertEquals(INITIAL_ELEMENTS.size(), set.size(), "Set size must remain unchanged when nothing new is added");
    }

    @Test
    void testAddAllWhenSealedThrows() {
        // GIVEN
        // seal the set
        sealed = true;
        Collection<Integer> toAdd = Collections.singletonList(50);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> set.addAll(toAdd), "addAll must throw IllegalStateException when the set is sealed");
    }

    @Test
    void testAddAllNullCollectionThrowsNPE() {
        // GIVEN
        Collection<Integer> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> set.addAll(nullCollection), "addAll should throw NullPointerException when the argument is null");
    }

    @Test
    void testAddAllMixedExistingAndNewElements() {
        // GIVEN – a collection that mixes existing and new elements
        Collection<Integer> mixed = Arrays.asList(20, 30, null, 40);
        // WHEN
        boolean changed = set.addAll(mixed);
        // THEN
        assertTrue(changed, "addAll should report a change when at least one new element is added");
        assertTrue(set.contains(30) && set.contains(40), "New elements must be present after addAll");
        // The size should increase only by the number of *new* distinct elements (30 and 40)
        assertEquals(INITIAL_ELEMENTS.size() + 2, set.size(), "Set size must increase only by the count of distinct new elements");
    }

    /**
     * Group: addAll – normal operation (unsealed)
     */
    @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
    @MethodSource("normalOperationProvider")
    void testAddAllNormalOperation(Collection<String> col, Object expected) {
        // Convert the String collection to a Set of Integer (or String) depending on test data
        // For simplicity we treat the collection as raw Objects and let the underlying set
        // handle type conversion; the test expectations are based on boolean return values
        // or thrown exceptions.
        // Use a SealableSet<String> for these cases because the JSON uses string literals.
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        // ensure there is an existing element for some cases
        stringSet.add("existing");
        if (col == null) {
            // Expected exception for null collection
            assertThrows((Class<? extends Throwable>) expected, () -> stringSet.addAll(null));
            return;
        }
        // When the collection is the literal "self", we pass the set itself.
        Collection<String> argument = col == Collections.singletonList("self") ? (Collection<String>) stringSet : col;
        if (expected instanceof Class) {
            // Expected exception
            assertThrows((Class<? extends Throwable>) expected, () -> stringSet.addAll(argument));
        } else {
            // Expected boolean result
            boolean result = stringSet.addAll(argument);
            assertEquals(expected, result);
        }
    }

    /**
     * Group: addAll – sealed set
     */
    @ParameterizedTest(name = "{index} ⇒ sealed, col={0}, expected={1}")
    @MethodSource("sealedSetProvider")
    void testAddAllSealedSet(Collection<String> col, Class<? extends Throwable> expected) {
        // seal the set before invoking
        sealed = true;
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        // No need to populate; the sealed check occurs first.
        if (col == null) {
            // According to the spec, sealed check wins, so we expect IllegalStateException
            assertThrows(expected, () -> stringSet.addAll(null));
        } else {
            assertThrows(expected, () -> stringSet.addAll(col));
        }
    }

    /**
     * Group: addAll – mixed existing and new elements
     */
    @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
    @MethodSource("mixedElementsProvider")
    void testAddAllMixedExistingAndNew(Collection<String> col, boolean expected) {
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        stringSet.add("existing");
        // ensure both are present
        stringSet.add("existing2");
        boolean result = stringSet.addAll(col);
        assertEquals(expected, result);
        // Verify that new elements are indeed added
        col.stream().filter(e -> !e.equals("existing") && !e.equals("existing2")).forEach(e -> assertTrue(stringSet.contains(e)));
    }

    /**
     * Group: addAll – collection with internal duplicates
     */
    @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
    @MethodSource("duplicatesProvider")
    void testAddAllInternalDuplicates(Collection<String> col, boolean expected) {
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        // make "dup" already present for first case
        stringSet.add("dup");
        boolean result = stringSet.addAll(col);
        assertEquals(expected, result);
    }

    @Test
    void testAddAllInternalDuplicatesAllExisting() {
        // Helper test for the second case where "a" is already in the set
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        stringSet.add("a");
        boolean result = stringSet.addAll(Arrays.asList("a", "a", "a"));
        assertFalse(result);
    }

    /**
     * Group: addAll – collection containing null element
     */
    @ParameterizedTest(name = "{index} ⇒ col={0}, expected={1}")
    @MethodSource("nullElementProvider")
    void testAddAllWithNullElements(Collection<Integer> col, boolean expected) {
        // The underlying set is a HashSet which permits null
        SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
        boolean result = intSet.addAll(col);
        assertEquals(expected, result);
        // Verify that null is present when expected true
        if (expected) {
            assertTrue(intSet.contains(null));
        }
    }

    /**
     * Group: addAll – collection is the same instance (self‑add)
     */
    @Test
    void testAddAllSelfAddReturnsFalse() {
        // The set already contains its own elements; adding itself should be a no‑op.
        boolean changed = set.addAll(set);
        assertFalse(changed, "Self‑add should result in no change and return false");
    }

    /**
     * Group: addAll – underlying set throws UnsupportedOperationException
     */
    @Test
    void testAddAllUnderlyingSetThrowsUnsupportedOperationException() {
        // Replace backing set with an unmodifiable set
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>(Arrays.asList("a", "b")));
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        setBackingSet(stringSet, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> stringSet.addAll(Collections.singletonList("any")), "addAll must propagate UnsupportedOperationException from the delegate");
    }

    /**
     * Group: addAll – sealed set with null collection
     */
    @Test
    void testAddAllSealedSetNullCollectionThrowsIllegalStateException() {
        sealed = true;
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        assertThrows(IllegalStateException.class, () -> stringSet.addAll(null), "When sealed, addAll should throw IllegalStateException before checking for null");
    }

    /**
     * Group: addAll – incompatible element type
     */
    @Test
    void testAddAllIncompatibleElementTypeThrowsClassCastException() {
        // Underlying set is typed to Integer
        SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
        // Attempt to add a collection of Strings
        Collection<String> wrongType = Collections.singletonList("string");
        // The compiler allows it because of raw types; we suppress warnings.
        @SuppressWarnings("unchecked")
        Collection raw = wrongType;
        assertThrows(ClassCastException.class, () -> intSet.addAll(raw), "Adding incompatible element types must propagate ClassCastException");
    }

    /**
     * Group: addAll – null element not allowed by underlying set
     */
    @Test
    void testAddAllNullNotAllowedByTreeSetThrowsNPE() {
        // TreeSet does not allow null (natural ordering)
        Set<Integer> treeSet = new TreeSet<>();
        SealableSet<Integer> intSet = new SealableSet<>(sealedSupplier);
        setBackingSet(intSet, treeSet);
        assertThrows(NullPointerException.class, () -> intSet.addAll(Collections.singletonList(null)), "Underlying TreeSet should throw NullPointerException for null elements");
    }

    /**
     * Group: addAll – collection iterator throws RuntimeException
     */
    @Test
    void testAddAllIteratorThrowsRuntimeException() {
        // Custom collection whose iterator throws
        Collection<Integer> badCollection = new Collection<Integer>() {

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Iterator<Integer> iterator() {
                return new Iterator<Integer>() {

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public Integer next() {
                        throw new RuntimeException("iterator failure");
                    }

                    @Override
                    public void remove() {
                    }
                };
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Integer integer) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends Integer> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        };
        assertThrows(RuntimeException.class, () -> set.addAll(badCollection), "addAll must propagate RuntimeException thrown by the collection's iterator");
    }
}
