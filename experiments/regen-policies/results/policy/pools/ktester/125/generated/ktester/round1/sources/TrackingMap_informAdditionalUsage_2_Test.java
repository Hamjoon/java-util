package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_2_Test {

    private TrackingMap<String, Integer> primary;

    private TrackingMap<String, Integer> secondary;

    private Map<String, Integer> primaryBacking;

    private Map<String, Integer> secondaryBacking;

    /**
     * A Set implementation whose {@code iterator()} method always throws an {@link IllegalStateException}.
     * Used to simulate a faulty readKeys collection.
     */
    private static class ThrowingSet<E> extends AbstractSet<E> {

        @Override
        public Iterator<E> iterator() {
            throw new IllegalStateException("Iterator failure");
        }

        @Override
        public int size() {
            // size is irrelevant; the iterator is never called for size()
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        primaryBacking = new HashMap<>();
        secondaryBacking = new HashMap<>();
        // Populate both backing maps with a few keys – the actual values are irrelevant for the tests
        primaryBacking.put("a", 1);
        primaryBacking.put("b", 2);
        primaryBacking.put("c", 3);
        primaryBacking.put("d", 4);
        primaryBacking.put("e", 5);
        primaryBacking.put("f", 6);
        primaryBacking.put("g", 7);
        primaryBacking.put("h", 8);
        primaryBacking.put("i", 9);
        primaryBacking.put("j", 10);
        secondaryBacking.putAll(primaryBacking);
        primary = new TrackingMap<>(primaryBacking);
        secondary = new TrackingMap<>(secondaryBacking);
    }

    @Test
    void testInformAdditionalUsageMergesReadKeys() {
        // Access keys on the secondary map – this should populate its readKeys set
        secondary.get("a");
        secondary.containsKey("b");
        // Verify secondary has recorded the accesses
        Set<String> secondaryUsed = secondary.keysUsed();
        assertEquals(Set.of("a", "b"), secondaryUsed, "Secondary map should have recorded accesses to 'a' and 'b'");
        // Primary map has not recorded any accesses yet
        assertTrue(primary.keysUsed().isEmpty(), "Primary map should start with an empty keysUsed set");
        // Merge the usage information from secondary into primary
        primary.informAdditionalUsage(secondary);
        // Primary should now contain the same keys that secondary recorded
        Set<String> primaryUsed = primary.keysUsed();
        assertEquals(Set.of("a", "b"), primaryUsed, "Primary map should have merged read keys from secondary");
    }

    @Test
    void testInformAdditionalUsageIsIdempotentForDuplicateKeys() {
        // Record a key twice in the secondary map
        secondary.get("a");
        // duplicate access
        secondary.get("a");
        // Merge once
        primary.informAdditionalUsage(secondary);
        assertEquals(Set.of("a"), primary.keysUsed(), "Primary should contain only one entry for 'a' after first merge");
        // Merge again – the set should not grow
        primary.informAdditionalUsage(secondary);
        assertEquals(Set.of("a"), primary.keysUsed(), "Primary should still contain only one entry for 'a' after second merge");
    }

    @Test
    void testInformAdditionalUsageWithNoReadKeysDoesNotChangePrimary() {
        // secondary has not accessed any keys – its keysUsed set is empty
        assertTrue(secondary.keysUsed().isEmpty(), "Secondary should have no used keys initially");
        // Merge – primary should remain unchanged (still empty)
        primary.informAdditionalUsage(secondary);
        assertTrue(primary.keysUsed().isEmpty(), "Primary should remain empty when merging from a map with no used keys");
    }

    @Test
    void testInformAdditionalUsageWithNullArgumentThrowsNPE() {
        // Cast null to the specific overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> primary.informAdditionalUsage((TrackingMap<String, Integer>) null), "Calling informAdditionalUsage with null should throw NullPointerException");
    }

    /**
     * Basic union – target and additional have disjoint read key sets.
     */
    @Test
    void testInformAdditionalUsageBasicUnion() {
        // Simulate accesses on both maps
        primary.get("A");
        primary.get("B");
        secondary.get("C");
        secondary.get("D");
        // Verify initial state
        assertEquals(Set.of("A", "B"), primary.keysUsed(), "Primary should initially contain A and B");
        assertEquals(Set.of("C", "D"), secondary.keysUsed(), "Secondary should initially contain C and D");
        // Merge
        primary.informAdditionalUsage(secondary);
        // Expect union of both sets
        assertEquals(Set.of("A", "B", "C", "D"), primary.keysUsed(), "After merge, primary should contain A, B, C, D");
    }

    /**
     * Overlap – additional shares a key with target; duplicates must not appear.
     */
    @Test
    void testInformAdditionalUsageWithOverlap() {
        primary.get("X");
        primary.get("Y");
        secondary.get("Y");
        secondary.get("Z");
        primary.informAdditionalUsage(secondary);
        assertEquals(Set.of("X", "Y", "Z"), primary.keysUsed(), "Union should contain X, Y, Z without duplicate Y");
    }

    /**
     * Empty additional – merging from a map with no recorded reads leaves target unchanged.
     */
    @Test
    void testInformAdditionalUsageWithEmptyAdditional() {
        primary.get("K1");
        // secondary does not record any reads
        assertTrue(secondary.keysUsed().isEmpty(), "Secondary should have no used keys");
        primary.informAdditionalUsage(secondary);
        assertEquals(Set.of("K1"), primary.keysUsed(), "Primary should remain unchanged after merging empty additional");
    }

    /**
     * Self‑reference – calling informAdditionalUsage on the same instance must be a no‑op.
     */
    @Test
    void testInformAdditionalUsageSelfReference() {
        primary.get("S1");
        primary.get("S2");
        // No exception should be thrown
        assertDoesNotThrow(() -> primary.informAdditionalUsage(primary), "Self‑reference should not throw");
        // State must be unchanged
        assertEquals(Set.of("S1", "S2"), primary.keysUsed(), "Self‑reference should leave keysUsed unchanged");
    }

    /**
     * Multiple additional maps – the target should accumulate keys from each additional map.
     */
    @Test
    void testInformAdditionalUsageMultipleCalls() {
        // Target starts with T
        primary.get("T");
        // First additional map
        TrackingMap<String, Integer> firstAdditional = new TrackingMap<>(new HashMap<>(primaryBacking));
        firstAdditional.get("A1");
        // Second additional map (shares T)
        TrackingMap<String, Integer> secondAdditional = new TrackingMap<>(new HashMap<>(primaryBacking));
        secondAdditional.get("A2");
        secondAdditional.get("T");
        // First merge
        primary.informAdditionalUsage(firstAdditional);
        // Second merge
        primary.informAdditionalUsage(secondAdditional);
        assertEquals(Set.of("T", "A1", "A2"), primary.keysUsed(), "After two merges, primary should contain T, A1, A2");
    }

    /**
     * Additional map with its internal readKeys set set to {@code null} via reflection.
     * The method should throw a NullPointerException when dereferencing it.
     */
    @Test
    void testInformAdditionalUsageAdditionalReadKeysNull() throws Exception {
        // Populate primary with some reads to ensure it is otherwise functional
        primary.get("X");
        primary.get("Y");
        // Force secondary's readKeys to null
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(secondary, null);
        assertThrows(NullPointerException.class, () -> primary.informAdditionalUsage(secondary), "If additional.readKeys is null, NPE should be thrown");
    }

    /**
     * Target map with its internal readKeys set set to {@code null} via reflection.
     * Any call to informAdditionalUsage should result in a NullPointerException.
     */
    @Test
    void testInformAdditionalUsageTargetReadKeysNull() throws Exception {
        // Populate secondary with a read so that the call attempts to add something
        secondary.get("A");
        // Nullify primary's readKeys
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(primary, null);
        assertThrows(NullPointerException.class, () -> primary.informAdditionalUsage(secondary), "If target.readKeys is null, NPE should be thrown");
    }

    /**
     * Additional map whose readKeys iterator throws a RuntimeException.
     * The exception should propagate out of informAdditionalUsage.
     */
    @Test
    void testInformAdditionalUsageAdditionalReadKeysThrows() throws Exception {
        // Create a custom Set whose iterator throws
        Set<String> throwingSet = new ThrowingSet<>();
        // Inject the throwing set into a TrackingMap instance via reflection
        TrackingMap<String, Integer> badAdditional = new TrackingMap<>(new HashMap<>(primaryBacking));
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(badAdditional, throwingSet);
        // Primary has at least one key recorded to make the call meaningful
        primary.get("T1");
        // Expect the RuntimeException (IllegalStateException) to bubble up
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> primary.informAdditionalUsage(badAdditional), "Exception from additional.readKeys iterator should propagate");
        assertEquals("Iterator failure", ex.getMessage(), "Exception message should match the one thrown by ThrowingSet");
    }
}
