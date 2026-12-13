package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.function.Function;
import java.util.function.BiFunction;

@ExtendWith(MockitoExtension.class)
class SealableSet_equals_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // default: mutable
        sealed = false;
        // supplier used by SealableSet
        sealedSupplier = () -> sealed;
        set = new SealableSet<>(sealedSupplier);
        // Populate the set with a known collection of elements (including null)
        set.add(10);
        set.add(20);
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – helps GC when many tests are run
        set = null;
        sealedSupplier = null;
    }

    /**
     * Provides arguments for the basic contract, delegation and edge‑case groups.
     *
     * Each {@code Arguments} entry contains:
     * <ul>
     *   <li>a short description (used only for readability in the test report)</li>
     *   <li>a freshly built {@link SealableSet} instance</li>
     *   <li>the object to compare with</li>
     *   <li>the expected boolean result of {@code equals}</li>
     * </ul>
     */
    Stream<org.junit.jupiter.params.provider.Arguments> equalsBooleanCases() {
        // Helper to create a SealableSet with the supplied elements
        BiFunction<Supplier<Boolean>, Integer[], SealableSet<Integer>> creator = (sup, elems) -> {
            SealableSet<Integer> s = new SealableSet<>(sup);
            for (Integer e : elems) {
                s.add(e);
            }
            return s;
        };
        // Helper to create a SealableSet that wraps an existing collection (used for the
        // "other" argument when we want a SealableSet rather than a plain Set)
        Function<Collection<Integer>, SealableSet<Integer>> wrapperCreator = coll -> {
            SealableSet<Integer> s = new SealableSet<>(() -> false);
            s.addAll(coll);
            return s;
        };
        return Stream.of(// ---- basic contract and delegation ---------------------------------
        arguments("Same elements {1,2,3} vs another SealableSet wrapping HashSet", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), wrapperCreator.apply(new HashSet<>(Arrays.asList(1, 2, 3))), true), arguments("Different elements {1,2,3} vs SealableSet wrapping {1,2}", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), wrapperCreator.apply(new HashSet<>(Arrays.asList(1, 2))), false), arguments("SealableSet {1,2,3} vs plain HashSet {1,2,3}", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), new HashSet<>(Arrays.asList(1, 2, 3)), true), arguments("SealableSet {1,2,3} vs TreeSet {1,2,3,4}", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), new TreeSet<>(Arrays.asList(3, 2, 1, 4)), false), arguments("SealableSet {1,2,3} vs null", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), null, false), arguments("SealableSet {1,2,3} vs unrelated String", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), "some string", false), arguments("Reflexive self‑comparison", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), "self", true), arguments("SealableSet {1,2,3} after adding extra 4 vs HashSet {1,2,3}", creator.apply(() -> false, new Integer[] { 1, 2, 3, 4 }), new HashSet<>(Arrays.asList(1, 2, 3)), false), // ---- edge cases ----------------------------------------------------
        arguments("Both empty sets", creator.apply(() -> false, new Integer[] {}), new HashSet<>(), true), arguments("Empty SealableSet vs non‑empty HashSet {42}", creator.apply(() -> false, new Integer[] {}), new HashSet<>(Collections.singleton(42)), false), arguments("SealableSet {null,1,2} vs HashSet with same elements", creator.apply(() -> false, new Integer[] { null, 1, 2 }), new HashSet<>(Arrays.asList(null, 1, 2)), true), arguments("SealableSet {null,1,2} vs HashSet {2,null,1} (different insertion order)", creator.apply(() -> false, new Integer[] { null, 1, 2 }), new HashSet<>(Arrays.asList(2, null, 1)), true), arguments("SealableSet {null,1,2} vs HashSet {1,2}", creator.apply(() -> false, new Integer[] { null, 1, 2 }), new HashSet<>(Arrays.asList(1, 2)), false), arguments("SealableSet {1,2,3} vs List [1,2,3]", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), Arrays.asList(1, 2, 3), false), arguments("SealableSet {1,2,3} vs unmodifiable Set with same elements", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), Collections.unmodifiableSet(new HashSet<>(Arrays.asList(1, 2, 3))), true), arguments("SealableSet {1,2,3} vs TreeSet {1,2,3}", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), new TreeSet<>(Arrays.asList(3, 2, 1)), true), arguments("SealableSet {1,2,3} vs TreeSet with duplicate element (1 appears twice)", creator.apply(() -> false, new Integer[] { 1, 2, 3 }), new TreeSet<>(Arrays.asList(3, 2, 1, 1)), true));
    }

    @Test
    void equalsIsReflexive() {
        assertEquals(set, set, "A set must be equal to itself (reflexive)");
    }

    @Test
    void equalsWithAnotherSealableSetHavingSameElements() {
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(null);
        assertEquals(set, other, "Two SealableSet instances with identical elements should be equal");
        assertEquals(other, set, "Equality must be symmetric");
    }

    @Test
    void equalsFailsWhenOtherHasDifferentElements() {
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        // different element (null missing, extra 30)
        other.add(30);
        assertNotEquals(set, other, "Sets with different contents must not be equal");
    }

    @Test
    void equalsHandlesNullArgument() {
        assertNotEquals(set, null, "A non‑null set must not be equal to null");
    }

    @Test
    void equalsHandlesDifferentType() {
        Set<Integer> hashSet = new HashSet<>(Arrays.asList(10, 20, null));
        assertEquals(set, hashSet, "SealableSet should be equal to any Set with the same elements");
        assertEquals(hashSet, set, "Equality must be symmetric with other Set implementations");
    }

    @Test
    void equalsWhenSealedStillDelegatesToUnderlyingSet() {
        // Populate both sets first (mutable state)
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(null);
        // Now seal the original set (and the supplier will return true for both)
        sealed = true;
        assertEquals(set, other, "Sealed state must not affect equality logic");
    }

    @Test
    void equalsConsidersOrderIrrelevant() {
        // Underlying Set semantics ignore order; verify with a different insertion order
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(null);
        other.add(20);
        other.add(10);
        assertEquals(set, other, "Order of insertion must not affect equality");
    }

    @Test
    void equalsIsConsistentAcrossMultipleInvocations() {
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(null);
        for (int i = 0; i < 5; i++) {
            assertEquals(set, other, "Equality should be consistent across repeated calls");
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("equalsBooleanCases")
    void equalsBooleanScenarios(String description, SealableSet<Integer> subject, Object other, boolean expected) {
        // Special handling for the "self" marker used in the reflexive case
        Object compareTo = "self".equals(other) ? subject : other;
        boolean result = subject.equals(compareTo);
        assertEquals(expected, result, () -> String.format("Failed case: %s – expected %s but got %s", description, expected, result));
    }

    @Test
    void equalsThrowsNullPointerExceptionWhenUnderlyingSetIsNull() throws Exception {
        // Build a normal SealableSet then replace its internal Set with null
        SealableSet<Integer> corrupted = new SealableSet<>(() -> false);
        Field setField = SealableSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(corrupted, null);
        assertThrows(NullPointerException.class, () -> corrupted.equals(new Object()), "When the wrapped Set reference is null, equals should throw NPE");
    }

    @Test
    void equalsPropagatesIllegalStateExceptionFromUnderlyingSet() throws Exception {
        // Custom Set implementation that throws IllegalStateException from equals()
        Set<Integer> throwingSet = new AbstractSet<Integer>() {

            @Override
            public Iterator<Integer> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean equals(Object o) {
                throw new IllegalStateException("boom");
            }
        };
        SealableSet<Integer> wrapper = new SealableSet<>(() -> false);
        Field setField = SealableSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        setField.set(wrapper, throwingSet);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> wrapper.equals(new Object()), "The wrapper must propagate IllegalStateException from the underlying Set");
        assertEquals("boom", ex.getMessage());
    }
}
