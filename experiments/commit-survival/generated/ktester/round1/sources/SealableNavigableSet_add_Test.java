package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_add_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The instance under test – created for each test method.
     */
    private SealableNavigableSet<Integer> intSet;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh, unsealed set
        sealedState = false;
        set = new SealableNavigableSet<>(sealedSupplier);
        sealedState = false;
        sealedSupplier = () -> sealedState;
        intSet = new SealableNavigableSet<>(sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        set = null;
        intSet = null;
    }

    static Stream<Arguments> basicAddProvider() {
        return Stream.of(// first insertion
        Arguments.of("alpha", true), // duplicate insertion
        Arguments.of("alpha", false));
    }

    @Test
    void addWhenUnsealedShouldSucceed() {
        assertTrue(intSet.add(10), "First addition of 10 should return true");
        assertTrue(intSet.contains(10), "Set should contain the newly added element");
        assertEquals(1, intSet.size(), "Size should reflect the added element");
    }

    @Test
    void addDuplicateWhenUnsealedShouldReturnFalse() {
        assertTrue(intSet.add(20), "Initial add should succeed");
        assertFalse(intSet.add(20), "Adding the same element again should return false");
        assertEquals(1, intSet.size(), "Size should not increase after duplicate add");
    }

    @Test
    void addNullWhenUnsealedShouldSucceed() {
        assertTrue(intSet.add(null), "Adding null should be allowed and return true");
        assertTrue(intSet.contains(null), "Set should contain null after addition");
        assertEquals(1, intSet.size(), "Size should count the null element");
    }

    @Test
    void addWhenSealedShouldThrowUnsupportedOperationException() {
        // seal the set
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> intSet.add(30), "Adding while sealed must throw UnsupportedOperationException");
    }

    @Test
    void addAfterSealingAndUnsealingShouldRespectCurrentState() {
        // Add while unsealed
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        // Seal and verify add fails
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> intSet.add(3));
        // Unseal again and verify add works
        sealedState = false;
        assertTrue(intSet.add(3), "After unsealing, add should succeed");
        assertTrue(intSet.contains(3));
        assertEquals(3, intSet.size());
    }

    @Test
    void addMultipleElementsAndVerifyReturnValues() {
        assertTrue(intSet.add(5), "First addition of 5 should return true");
        assertTrue(intSet.add(10), "First addition of 10 should return true");
        assertFalse(intSet.add(5), "Second addition of 5 should return false");
        assertTrue(intSet.contains(5));
        assertTrue(intSet.contains(10));
        assertEquals(2, intSet.size(), "Set size should reflect only unique elements");
    }

    /* --------------------------------------------------------------------- *
     *  Helper to inject a custom underlying NavigableSet via reflection.
     * --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private <E> void injectUnderlyingSet(SealableNavigableSet<E> wrapper, NavigableSet<E> underlying) {
        try {
            Field f = SealableNavigableSet.class.getDeclaredField("navSet");
            f.setAccessible(true);
            f.set(wrapper, underlying);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject underlying set", e);
        }
    }

    @ParameterizedTest(name = "[{index}] add ''{0}'' to unsealed set → expect {1}")
    @MethodSource("basicAddProvider")
    void addBasicBehavior_StringSet(String element, boolean expectedResult) {
        // Underlying set: natural‑ordering TreeSet (null not allowed)
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        boolean result = set.add(element);
        assertEquals(expectedResult, result, "add('" + element + "') should return " + expectedResult);
    }

    @Test
    void addWhenSealed_ShouldThrowIllegalStateException() {
        // Underlying set: any NavigableSet – we use TreeSet<String>
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        // seal the set
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> set.add("beta"), "When sealed, add(E) must throw IllegalStateException before delegating");
    }

    @Test
    void addNullToTreeSetWithoutNullSupport_ShouldPropagateNullPointerException() {
        // TreeSet with natural ordering does not accept null
        NavigableSet<String> underlying = new TreeSet<>();
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertThrows(NullPointerException.class, () -> set.add(null), "NullPointerException from underlying TreeSet must be propagated");
    }

    @Test
    void addNullWhenUnderlyingSetAllowsNull_ShouldReturnTrue() {
        // TreeSet with Comparator.nullsFirst permits null
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableSet<String> underlying = new TreeSet<>(nullFriendly);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertTrue(set.add(null), "Adding null to a null‑friendly set should succeed");
        assertTrue(set.contains(null), "Set must contain the null element after addition");
        assertEquals(1, set.size(), "Size should reflect the added null element");
    }

    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void addIncompatibleType_ShouldPropagateClassCastException() {
        // Underlying set expects String values
        NavigableSet<String> underlying = new TreeSet<>();
        // raw to bypass compile‑time check
        SealableNavigableSet rawSet = new SealableNavigableSet(sealedSupplier);
        injectUnderlyingSet(rawSet, underlying);
        assertThrows(ClassCastException.class, // 123 is an Integer, not a String
        () -> rawSet.add(123), "Adding an element of incompatible type must propagate ClassCastException");
    }

    @Test
    void addToUnmodifiableNavigableSet_ShouldThrowUnsupportedOperationException() {
        // Wrap a TreeSet with Collections.unmodifiableNavigableSet
        NavigableSet<String> modifiable = new TreeSet<>();
        NavigableSet<String> unmodifiable = Collections.unmodifiableNavigableSet(modifiable);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> set.add("gamma"), "Adding to an unmodifiable underlying set must throw UnsupportedOperationException");
    }

    @Test
    void sealedStateShouldPreemptNullCheck() {
        // Underlying set that would accept null (nullsFirst comparator)
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableSet<String> underlying = new TreeSet<>(nullFriendly);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        // seal the set
        sealedState = true;
        assertThrows(IllegalStateException.class, () -> set.add(null), "When sealed, add(null) must throw IllegalStateException before any null handling");
    }

    @Test
    void addElementRejectedByComparator_ShouldPropagateIllegalArgumentException() {
        // Comparator that refuses the value "forbidden"
        Comparator<String> rejectingComparator = (a, b) -> {
            if ("forbidden".equals(a) || "forbidden".equals(b)) {
                throw new IllegalArgumentException("Forbidden value");
            }
            return a.compareTo(b);
        };
        NavigableSet<String> underlying = new TreeSet<>(rejectingComparator);
        SealableNavigableSet<String> set = new SealableNavigableSet<>(sealedSupplier);
        injectUnderlyingSet(set, underlying);
        assertThrows(IllegalArgumentException.class, () -> set.add("forbidden"), "Comparator‑based IllegalArgumentException must be propagated");
    }
}
