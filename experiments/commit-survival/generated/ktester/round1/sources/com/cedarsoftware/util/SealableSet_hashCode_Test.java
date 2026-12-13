package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SealableSet_hashCode_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed;

    private Supplier<Boolean> sealedSupplier;

    /**
     * Simple test key class that overrides {@code hashCode()} and {@code equals()}.
     */
    static final class TestKey {

        private final int id;

        TestKey(int id) {
            this.id = id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public boolean equals(Object obj) {
            return obj instanceof TestKey && ((TestKey) obj).id == this.id;
        }

        @Override
        public String toString() {
            return "TestKey{" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // The constructor that accepts a Supplier is assumed to exist.
        set = new SealableSet<>(sealedSupplier);
    }

    /* Helper to inject a custom underlying Set into SealableSet via reflection */
    private static <T> void injectUnderlyingSet(SealableSet<T> sealableSet, Set<T> underlying) {
        try {
            Field f = SealableSet.class.getDeclaredField("set");
            f.setAccessible(true);
            f.set(sealableSet, underlying);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject underlying set", e);
        }
    }

    @Test
    void hashCodeIsEqualForEqualSets() {
        SealableSet<Integer> other = new SealableSet<>(sealedSupplier);
        other.add(10);
        other.add(20);
        other.add(null);
        assertEquals(set, other, "Sets with the same elements should be equal");
        assertEquals(set.hashCode(), other.hashCode(), "Equal sets must have identical hashCode values");
    }

    @Test
    void hashCodeChangesWhenSetIsModified() {
        int originalHash = set.hashCode();
        set.add(30);
        assertNotEquals(originalHash, set.hashCode(), "hashCode should change after the set is mutated");
    }

    @Test
    void hashCodeUnaffectedBySealedState() {
        int hashBeforeSeal = set.hashCode();
        // change sealed state, but underlying data stays the same
        sealed = true;
        assertEquals(hashBeforeSeal, set.hashCode(), "Sealed/unsealed state must not influence hashCode");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void hashCodeEmptyUnderlyingSet() {
        // Verify that hashCode() of SealableSet returns the hash code of an empty underlying set.
        Set<Integer> underlying = new HashSet<>();
        injectUnderlyingSet(set, underlying);
        assertEquals(underlying.hashCode(), set.hashCode(), "Hash code of an empty SealableSet should match that of an empty HashSet (0).");
    }

    @Test
    void hashCodeNonEmptyUnderlyingSet() {
        // Confirm that hashCode() forwards the hash code of a populated underlying set.
        Set<String> underlying = Set.of("a", "b", "c");
        //noinspection unchecked
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(stringSet, underlying);
        assertEquals(underlying.hashCode(), stringSet.hashCode(), "Hash code should be identical to the wrapped non‑empty set's hash code.");
    }

    @Test
    void hashCodeUnderlyingSetContainingNull() {
        // Check that hashCode() works correctly when the wrapped set contains a null element.
        Set<Object> underlying = new HashSet<>(Arrays.asList(null, "x"));
        //noinspection unchecked
        SealableSet<Object> objSet = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(objSet, underlying);
        assertEquals(underlying.hashCode(), objSet.hashCode(), "Hash code must correctly account for a null element (treated as 0).");
    }

    @Test
    void hashCodeChangesAfterMutation() {
        // Verify that hashCode changes after the set is mutated.
        Set<Integer> underlying = new HashSet<>();
        injectUnderlyingSet(set, underlying);
        int before = set.hashCode();
        // mutate via SealableSet API
        set.add(42);
        int after = set.hashCode();
        assertNotEquals(before, after, "Hash code should change after adding an element to the set.");
    }

    @Test
    void hashCodeConsistencyAcrossMultipleCalls() {
        // Ensure that repeated invocations of hashCode() on the same immutable underlying set return the same result.
        Set<Integer> underlying = Set.of(1, 2, 3);
        injectUnderlyingSet(set, underlying);
        int first = set.hashCode();
        int second = set.hashCode();
        int third = set.hashCode();
        assertEquals(first, second, "First and second hashCode calls must be equal.");
        assertEquals(second, third, "Second and third hashCode calls must be equal.");
    }

    @Test
    void hashCodeEqualSealableSetInstances() {
        // Two SealableSet objects wrapping equal underlying sets must have identical hash codes.
        Set<String> underlyingA = Set.of("x", "y", "z");
        // equal but different instance
        Set<String> underlyingB = new HashSet<>(Arrays.asList("z", "y", "x"));
        SealableSet<String> a = new SealableSet<>(sealedSupplier);
        SealableSet<String> b = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(a, underlyingA);
        injectUnderlyingSet(b, underlyingB);
        assertEquals(a, b, "Two SealableSet instances with equal contents should be equal.");
        assertEquals(a.hashCode(), b.hashCode(), "Equal SealableSet instances must have identical hash codes.");
    }

    @Test
    void hashCodeDifferentUnderlyingSets() {
        // Verify that different underlying contents produce different hash codes.
        Set<Integer> setOne = Set.of(1, 2, 3);
        Set<Integer> setTwo = Set.of(4, 5, 6);
        SealableSet<Integer> a = new SealableSet<>(sealedSupplier);
        SealableSet<Integer> b = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(a, setOne);
        injectUnderlyingSet(b, setTwo);
        assertNotEquals(a, b, "Sets with different contents should not be equal.");
        assertNotEquals(a.hashCode(), b.hashCode(), "Different underlying sets should yield different hash codes.");
    }

    @Test
    void hashCodeUnderlyingTreeSetVsHashSet() {
        // TreeSet order‑independence test – its hash code should match that of a HashSet with the same elements.
        TreeSet<String> treeSet = new TreeSet<>(List.of("b", "a", "c"));
        Set<String> hashSet = Set.of("a", "b", "c");
        SealableSet<String> treeWrapped = new SealableSet<>(sealedSupplier);
        SealableSet<String> hashWrapped = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(treeWrapped, treeSet);
        injectUnderlyingSet(hashWrapped, hashSet);
        assertEquals(treeSet.hashCode(), treeWrapped.hashCode(), "TreeSet wrapped hash code should equal its own hashCode.");
        assertEquals(hashSet.hashCode(), hashWrapped.hashCode(), "HashSet wrapped hash code should equal its own hashCode.");
        assertEquals(treeWrapped.hashCode(), hashWrapped.hashCode(), "Hash codes of equivalent TreeSet and HashSet wrappers must be identical.");
    }

    @Test
    void hashCodeUnderlyingSetWithCustomObjects() {
        // Verify that SealableSet forwards the hash code computed from custom objects.
        Set<TestKey> underlying = Set.of(new TestKey(10), new TestKey(20));
        SealableSet<TestKey> customSet = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(customSet, underlying);
        assertEquals(underlying.hashCode(), customSet.hashCode(), "Hash code must reflect the custom objects' hash codes.");
    }

    @Test
    void hashCodeAfterClearOperation() {
        // After clearing, hash code should equal that of an empty set (0).
        Set<String> underlying = new HashSet<>(Arrays.asList("alpha", "beta"));
        // Use a SealableSet<String> that matches the underlying type
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(stringSet, underlying);
        // should empty the underlying set
        stringSet.clear();
        assertTrue(underlying.isEmpty(), "Underlying set should be empty after clear().");
        assertEquals(0, stringSet.hashCode(), "Hash code after clearing should be 0 (empty set).");
    }

    @Test
    void hashCodeAfterRemovalOfElement() {
        // Removing an element must change the hash code accordingly.
        Set<String> underlying = new HashSet<>(Arrays.asList("one", "two", "three"));
        // Use a SealableSet<String> that matches the underlying type
        SealableSet<String> stringSet = new SealableSet<>(sealedSupplier);
        injectUnderlyingSet(stringSet, underlying);
        int before = stringSet.hashCode();
        // mutate via SealableSet API
        stringSet.remove("two");
        int after = stringSet.hashCode();
        assertNotEquals(before, after, "Hash code must change after removal of an element.");
        // Verify that the new hash matches the hash of the expected underlying set.
        Set<String> expected = new HashSet<>(Arrays.asList("one", "three"));
        assertEquals(expected.hashCode(), after, "Hash code after removal should equal the hash of the resulting set.");
    }

    @Test
    void hashCodeLargeUnderlyingSet() {
        // Scalability test with 1,000 integers.
        Set<Integer> largeSet = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toSet());
        injectUnderlyingSet(set, largeSet);
        assertEquals(largeSet.hashCode(), set.hashCode(), "Hash code of a large underlying set must be forwarded unchanged.");
    }
}
