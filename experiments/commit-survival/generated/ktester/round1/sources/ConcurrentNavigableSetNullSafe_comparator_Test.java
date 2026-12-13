package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_comparator_Test {

    // A reusable comparator for tests that need a non‑null comparator
    private static Comparator<String> lengthComparator;

    @BeforeAll
    static void setupBeforeAll() {
        // Comparator that orders strings by their length, treating null as length 0
        lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources if any (none in this case)
        lengthComparator = null;
    }

    private static Stream<String> nullComparatorMutationProvider() {
        return Stream.of("add", "clear", "remove");
    }

    private static Stream<Arguments> comparatorConsistencyProvider() {
        Comparator<Integer> naturalInt = Comparator.naturalOrder();
        Comparator<String> reverseStr = Comparator.reverseOrder();
        Comparator<Long> naturalLong = Comparator.naturalOrder();
        return Stream.of(Arguments.of(ConcurrentNavigableSetNullSafe.class, "add", naturalInt), Arguments.of(ConcurrentNavigableSetNullSafe.class, "clear", reverseStr), Arguments.of(ConcurrentNavigableSetNullSafe.class, "remove", naturalLong));
    }

    /**
     * Helper that returns a small list of sample values appropriate for the
     * element type used in the parameterized test.
     */
    private static List<Object> sampleValuesFor(Class<?> type) {
        if (type == Integer.class) {
            return Arrays.asList(1, 2, 3);
        } else if (type == String.class) {
            return Arrays.asList("a", "bb", "ccc");
        } else if (type == Long.class) {
            return Arrays.asList(10L, 20L, 30L);
        } else if (type == Double.class) {
            return Arrays.asList(1.1, 2.2, 3.3);
        } else if (type == Character.class) {
            return Arrays.asList('x', 'y', 'z');
        }
        return Collections.emptyList();
    }

    /**
     * Verify that the default (no‑arg) constructor returns a null comparator,
     * meaning natural ordering is used.
     */
    @Test
    void comparatorDefaultConstructor_returnsNull() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.comparator(), "Comparator should be null when the default constructor is used (natural ordering).");
    }

    /**
     * Verify that the constructor receiving a comparator returns the same instance
     * via {@code comparator()}.
     */
    @Test
    void comparatorConstructor_returnsProvidedComparator() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertSame(lengthComparator, set.comparator(), "Comparator returned by comparator() should be the same instance supplied to the constructor.");
    }

    /**
     * Verify that a collection‑based constructor without an explicit comparator
     * still returns a null comparator.
     */
    @Test
    void comparatorCollectionConstructor_withoutComparator_returnsNull() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(java.util.Collections.emptyList());
        assertNull(set.comparator(), "Comparator should be null when collection constructor is used without an explicit comparator.");
    }

    /**
     * Verify that a collection‑based constructor with an explicit comparator
     * returns that comparator.
     */
    @Test
    void comparatorCollectionConstructor_withComparator_returnsProvidedComparator() {
        java.util.List<String> list = java.util.Arrays.asList("a", "bb", null);
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(list, lengthComparator);
        assertSame(lengthComparator, set.comparator(), "Comparator returned by comparator() should match the comparator supplied to the collection+comparator constructor.");
    }

    /**
     * Ensure that the comparator remains unchanged after mutating the set.
     */
    @Test
    void comparatorRemainsSameAfterModifications() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        assertSame(lengthComparator, set.comparator());
        // Mutate the set
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("kiwi"));
        // Comparator should still be the original one
        assertSame(lengthComparator, set.comparator(), "Comparator should not change after adding elements.");
    }

    /**
     * Custom comparator test – verifies that a user‑defined comparator is
     * returned unchanged.
     */
    @Test
    void comparatorCustomImplementation_returnsSameInstance() {
        Comparator<String> byLength = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(byLength);
        assertSame(byLength, set.comparator(), "The custom comparator supplied at construction must be returned unchanged.");
    }

    /**
     * Null comparator must stay null after various mutating operations.
     */
    @ParameterizedTest(name = "[{index}] operation={0}")
    @MethodSource("nullComparatorMutationProvider")
    void comparatorNullRemainsNullAfterOperations(String operation) {
        NavigableSet<Double> set = new ConcurrentNavigableSetNullSafe<>();
        assertNull(set.comparator(), "Comparator should initially be null.");
        // Perform the operation described by the test data
        switch(operation) {
            case "add":
                set.add(1.1);
                set.add(2.2);
                set.add(3.3);
                break;
            case "clear":
                set.add(4.4);
                set.add(5.5);
                set.clear();
                break;
            case "remove":
                set.add(6.6);
                set.add(7.7);
                set.remove(6.6);
                break;
            default:
                fail("Unsupported operation: " + operation);
        }
        assertNull(set.comparator(), "Comparator must remain null after operation '" + operation + "'.");
    }

    /**
     * Parameterized test that checks comparator consistency after a series of
     * mutating operations for several element types and comparators.
     */
    @ParameterizedTest(name = "[{index}] type={0}, operation={1}")
    @MethodSource("comparatorConsistencyProvider")
    void comparatorConsistencyAfterMutations(Class<?> type, String operation, Comparator<?> comparator) throws Exception {
        // Build a set instance with the supplied comparator (may be null)
        NavigableSet<?> set;
        if (comparator == null) {
            // Use the no‑arg constructor for null comparator
            set = (NavigableSet<?>) type.getDeclaredConstructor().newInstance();
        } else {
            // Use the (Comparator) constructor via reflection because the generic type is erased
            set = (NavigableSet<?>) type.getDeclaredConstructor(Comparator.class).newInstance(comparator);
        }
        // Verify initial comparator state
        assertEquals(comparator, set.comparator(), "Initial comparator does not match the one supplied at construction.");
        // Apply the mutating operation
        switch(operation) {
            case "add":
                // Add a few sample values (cast to raw type for simplicity)
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                break;
            case "clear":
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                ((NavigableSet<Object>) set).clear();
                break;
            case "remove":
                ((NavigableSet<Object>) set).addAll(sampleValuesFor(type));
                ((NavigableSet<Object>) set).remove(sampleValuesFor(type).get(0));
                break;
            default:
                fail("Unsupported operation: " + operation);
        }
        // After mutation the comparator must still be the original instance (or null)
        assertEquals(comparator, set.comparator(), "Comparator changed after operation '" + operation + "'.");
    }

    /**
     * Serialization round‑trip test – ensures that after serializing and
     * deserializing a set, {@code comparator()} still returns the original
     * comparator (or an equivalent one if the comparator is serializable).
     */
    @Test
    void comparatorAfterSerializationRoundTrip_returnsOriginalComparator() throws Exception {
        // Use a serializable comparator (natural order of String is serializable)
        Comparator<String> comparator = Comparator.naturalOrder();
        ConcurrentNavigableSetNullSafe<String> original = new ConcurrentNavigableSetNullSafe<>(comparator);
        original.add("alpha");
        original.add("beta");
        // Serialize
        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
            oos.flush();
            serialized = baos.toByteArray();
        }
        // Deserialize
        ConcurrentNavigableSetNullSafe<String> deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
            ObjectInputStream ois = new ObjectInputStream(bais)) {
            deserialized = (ConcurrentNavigableSetNullSafe<String>) ois.readObject();
        }
        // Verify that the comparator after deserialization is the same (or equal)
        Comparator<?> after = deserialized.comparator();
        assertNotNull(after, "Comparator should not be null after deserialization.");
        assertEquals(comparator.getClass(), after.getClass(), "Comparator class should be preserved after serialization.");
        // For natural order, equals() is not overridden, so we compare class identity
        // and also ensure that ordering behaviour is unchanged.
        List<String> sorted = new ArrayList<>(deserialized);
        @SuppressWarnings("unchecked")
        Comparator<? super String> comp = (Comparator<? super String>) after;
        sorted.sort(comp);
        assertEquals(Arrays.asList("alpha", "beta"), sorted, "Comparator must correctly order elements after deserialization.");
    }
}
