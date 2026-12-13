package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_2_Test {

    private TrackingMap<String, Integer> primaryMap;

    private TrackingMap<String, Integer> secondaryMap;

    private Map<String, Integer> primaryBacking;

    private Map<String, Integer> secondaryBacking;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh backing maps for each test to guarantee isolation
        primaryBacking = new HashMap<>();
        secondaryBacking = new HashMap<>();
        // Populate the backing maps – the actual values are irrelevant for the
        // read‑key tracking behaviour, but they give the map a realistic state.
        primaryBacking.put("A", 1);
        primaryBacking.put("B", 2);
        secondaryBacking.put("C", 3);
        secondaryBacking.put("D", 4);
        // Construct the TrackingMap instances under test
        primaryMap = new TrackingMap<>(primaryBacking);
        secondaryMap = new TrackingMap<>(secondaryBacking);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly required but clarifies intent
        primaryMap = null;
        secondaryMap = null;
        primaryBacking = null;
        secondaryBacking = null;
    }

    private static Stream<Arguments> provideAddingKeysFromAnotherTrackingMap() {
        return Stream.of(// 1. both empty
        Arguments.of("Both target and additional empty", Collections.emptySet(), Collections.emptySet(), Collections.emptySet(), false, false), // 2. target empty, additional has ["alpha","beta"]
        Arguments.of("Target empty, additional has alpha,beta", Collections.emptySet(), new HashSet<>(Arrays.asList("alpha", "beta")), new HashSet<>(Arrays.asList("alpha", "beta")), false, false), // 3. target ["alpha","beta"], additional ["gamma","delta"]
        Arguments.of("Target alpha,beta; additional gamma,delta", new HashSet<>(Arrays.asList("alpha", "beta")), new HashSet<>(Arrays.asList("gamma", "delta")), new HashSet<>(Arrays.asList("alpha", "beta", "gamma", "delta")), false, false), // 4. overlapping key "beta" and new "epsilon"
        Arguments.of("Target alpha,beta; additional beta,epsilon", new HashSet<>(Arrays.asList("alpha", "beta")), new HashSet<>(Arrays.asList("beta", "epsilon")), new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")), false, false), // 5. self‑merge (same instance)
        Arguments.of("Self‑merge should be no‑op", new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")), Collections.emptySet(), new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")), true, false), // 6. defensive copy – add to additional after call
        Arguments.of("Defensive copy – additional mutated after merge", new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")), new HashSet<>(Arrays.asList("zeta")), new HashSet<>(Arrays.asList("alpha", "beta", "epsilon")), false, true));
    }

    /**
     * Utility to invoke the collection‑based overload for convenience.
     */
    private void informAdditionalUsage(TrackingMap<String, Integer> map, Collection<String> keys) {
        map.informAdditionalUsage(keys);
    }

    /**
     * Verify that {@code informAdditionalUsage(TrackingMap)} merges the set of
     * read keys from the supplied map into the current map.
     */
    @Test
    void testInformAdditionalUsageMergesReadKeys() {
        // GIVEN – mark some keys as "read" in each map via the collection overload
        Collection<String> primaryRead = Arrays.asList("A", "B");
        Collection<String> secondaryRead = Arrays.asList("C", "D");
        primaryMap.informAdditionalUsage(primaryRead);
        secondaryMap.informAdditionalUsage(secondaryRead);
        // WHEN – merge secondary's read‑key set into primary
        primaryMap.informAdditionalUsage(secondaryMap);
        // THEN – primary should contain the union of both key sets
        Set<String> expected = new HashSet<>(Arrays.asList("A", "B", "C", "D"));
        assertEquals(expected, primaryMap.keysUsed(), "Primary map should contain all keys read in both maps");
        // AND – secondary map must remain unchanged
        assertEquals(new HashSet<>(secondaryRead), secondaryMap.keysUsed(), "Secondary map's read‑key set must not be altered");
    }

    /**
     * Verify that invoking the method with an empty additional map does not
     * modify the original map's read‑key set.
     */
    @Test
    void testInformAdditionalUsageWithEmptyAdditional() {
        // GIVEN – primary map has some read keys, secondary map is empty
        primaryMap.informAdditionalUsage(Arrays.asList("X", "Y"));
        // secondaryMap has no read keys (default empty set)
        // WHEN
        primaryMap.informAdditionalUsage(secondaryMap);
        // THEN – primary's read‑key set stays the same
        Set<String> expected = new HashSet<>(Arrays.asList("X", "Y"));
        assertEquals(expected, primaryMap.keysUsed(), "Primary map's read‑key set should remain unchanged when merging an empty map");
    }

    /**
     * Verify that calling the method with the same instance does not throw
     * an exception and leaves the read‑key set unchanged (self‑merge is a no‑op).
     */
    @Test
    void testInformAdditionalUsageSelfMergeIsNoOp() {
        // GIVEN – some read keys are recorded
        primaryMap.informAdditionalUsage(Arrays.asList("M", "N"));
        // WHEN – merge the map with itself
        primaryMap.informAdditionalUsage(primaryMap);
        // THEN – the read‑key set should be unchanged
        Set<String> expected = new HashSet<>(Arrays.asList("M", "N"));
        assertEquals(expected, primaryMap.keysUsed(), "Self‑merge should not alter the read‑key set");
    }

    /**
     * Parameterised test covering the "Adding keys from another TrackingMap"
     * group. Each case builds the appropriate target and additional maps,
     * performs the merge and asserts the expected key set.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideAddingKeysFromAnotherTrackingMap")
    void testAddingKeysFromAnotherTrackingMap(String description, Set<String> targetInitial, Set<String> additionalInitial, Set<String> expected, boolean sameInstance, boolean addAfterCall) throws Exception {
        // Build target
        TrackingMap<String, Integer> target = new TrackingMap<>(new HashMap<>());
        target.informAdditionalUsage(targetInitial);
        // Build additional
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(additionalInitial);
        // If the test case wants to use the same instance, point additional to target
        if (sameInstance) {
            additional = target;
        }
        // Perform the merge
        target.informAdditionalUsage(additional);
        // If we need to add more keys to the additional map AFTER the call,
        // we do it now to verify defensive copying.
        if (addAfterCall) {
            additional.informAdditionalUsage(Collections.singleton("zeta"));
        }
        assertEquals(expected, target.keysUsed(), "After informAdditionalUsage the target's keysUsed() should match expected.");
    }

    /**
     * Verify that passing a {@code null} argument results in a
     * {@link NullPointerException}.
     */
    @Test
    void testNullAdditionalArgument() {
        // Cast null to the TrackingMap overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> primaryMap.informAdditionalUsage((TrackingMap<String, Integer>) null), "Passing null should throw NullPointerException");
    }

    /**
     * Additional map contains a {@code null} key – ensure the target set also
     * contains {@code null}.
     */
    @Test
    void testAdditionalMapContainsNullKey() {
        // Prepare additional map with null and a normal key
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(null, "omega"));
        // Merge
        primaryMap.informAdditionalUsage(additional);
        Set<String> expected = new HashSet<>(Arrays.asList(null, "omega"));
        assertEquals(expected, primaryMap.keysUsed(), "Target should contain null key along with other keys");
    }

    /**
     * Multiple sequential calls – union of all keys must be retained.
     */
    @Test
    void testMultipleSequentialInformAdditionalUsageCalls() {
        // First additional map
        TrackingMap<String, Integer> first = new TrackingMap<>(new HashMap<>());
        first.informAdditionalUsage(Arrays.asList("a", "b"));
        // Second additional map
        TrackingMap<String, Integer> second = new TrackingMap<>(new HashMap<>());
        second.informAdditionalUsage(Arrays.asList("b", "c", "d"));
        // Perform two merges
        primaryMap.informAdditionalUsage(first);
        primaryMap.informAdditionalUsage(second);
        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c", "d"));
        assertEquals(expected, primaryMap.keysUsed(), "After two merges the target must contain the union of all keys");
    }

    /**
     * Ensure that the additional map is not modified by the call.
     */
    @Test
    void testInformUsageDoesNotModifyAdditionalMap() {
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("x", "y"));
        // Capture state before call
        Set<String> before = new HashSet<>(additional.keysUsed());
        primaryMap.informAdditionalUsage(additional);
        // Verify additional unchanged
        assertEquals(before, additional.keysUsed(), "Additional map's keysUsed() must remain unchanged after the call");
    }

    /**
     * Verify that the method works with non‑String key types (Integer).
     */
    @Test
    void testUsingNonStringKeyTypes() {
        TrackingMap<Integer, String> target = new TrackingMap<>(new HashMap<>());
        TrackingMap<Integer, String> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(1, 2, 3));
        target.informAdditionalUsage(additional);
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, target.keysUsed(), "Integer‑keyed TrackingMap should contain the integer keys after merge");
    }

    /**
     * Target already contains all keys from additional – result should be unchanged.
     */
    @Test
    void testTargetAlreadyContainsAllKeysFromAdditional() {
        primaryMap.informAdditionalUsage(Arrays.asList("alpha", "beta"));
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("alpha", "beta"));
        primaryMap.informAdditionalUsage(additional);
        Set<String> expected = new HashSet<>(Arrays.asList("alpha", "beta"));
        assertEquals(expected, primaryMap.keysUsed(), "When target already has all keys, the set should stay the same");
    }

    /**
     * Empty additional map after target already has keys – no change expected.
     */
    @Test
    void testEmptyAdditionalMapAfterTargetHasKeys() {
        primaryMap.informAdditionalUsage(Arrays.asList("m", "n"));
        TrackingMap<String, Integer> emptyAdditional = new TrackingMap<>(new HashMap<>());
        primaryMap.informAdditionalUsage(emptyAdditional);
        Set<String> expected = new HashSet<>(Arrays.asList("m", "n"));
        assertEquals(expected, primaryMap.keysUsed(), "Merging an empty map must not affect existing keys");
    }

    /**
     * Type mismatch between target and additional map – expect {@link ClassCastException}.
     */
    @Test
    void testTypeMismatchBetweenTargetAndAdditionalMap() {
        // Target expects String keys
        TrackingMap<String, Object> target = new TrackingMap<>(new HashMap<>());
        // Additional holds Integer keys
        TrackingMap<Integer, String> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList(1, 2));
        // The raw call circumvents compile‑time generics; at runtime a ClassCastException
        // should be thrown when the Integer keys are added to the target's Set<String>.
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unchecked")
            TrackingMap rawTarget = (TrackingMap) target;
            rawTarget.informAdditionalUsage(additional);
        }, "Mismatched key types should cause ClassCastException");
    }

    /**
     * Additional map whose internal {@code readKeys} field has been set to {@code null}
     * via reflection – should cause a {@link NullPointerException}.
     */
    @Test
    void testAdditionalMapWithNullInternalReadKeysSet() throws Exception {
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        // Use reflection to set the private readKeys field to null
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(additional, null);
        assertThrows(NullPointerException.class, () -> primaryMap.informAdditionalUsage(additional), "If additional.readKeys is null, a NullPointerException should be thrown");
    }

    /**
     * Target map constructed with an unmodifiable {@code readKeys} set – merging
     * should throw {@link UnsupportedOperationException}.
     */
    @Test
    void testTargetMapWithUnmodifiableReadKeysSet() throws Exception {
        // Construct a normal map first
        TrackingMap<String, Integer> target = new TrackingMap<>(new HashMap<>());
        // Replace its readKeys with an unmodifiable set
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        Set<String> unmodifiable = Collections.unmodifiableSet(new HashSet<>());
        readKeysField.set(target, unmodifiable);
        // Prepare a normal additional map
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.informAdditionalUsage(Arrays.asList("x"));
        assertThrows(UnsupportedOperationException.class, () -> target.informAdditionalUsage(additional), "Adding to an unmodifiable readKeys set must throw UnsupportedOperationException");
    }
}
