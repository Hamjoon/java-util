package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrackingMap_informAdditionalUsage_2_Test {

    /**
     * Parameter provider for normal merging scenarios.
     */
    private static Stream<Arguments> normalMergingProvider() {
        return Stream.of(// simple union, no overlap
        Arguments.of(// primary entries
        Map.of("k1", 1, "k2", 2), // primary accessed keys
        Set.of("k1"), // additional entries
        Map.of("a", 10, "b", 20), // additional accessed keys
        Set.of("a", "b"), // expected union
        Set.of("k1", "a", "b")), // overlap between maps – duplicates must not appear
        Arguments.of(Map.of("x", 1, "y", 2), Set.of("x"), Map.of("z", 3), Set.of(), Set.of("x")), // more complex case
        Arguments.of(Map.of("keyA", 1, "keyB", 2), Set.of("keyA", "keyB"), Map.of("keyA", 10, "keyC", 30), Set.of("keyA", "keyC"), Set.of("keyA", "keyB", "keyC")));
    }

    /**
     * Helper to set the private {@code readKeys} field via reflection.
     */
    private static <K, V> void setReadKeys(TrackingMap<K, V> map, Set<K> newSet) throws Exception {
        Field f = TrackingMap.class.getDeclaredField("readKeys");
        f.setAccessible(true);
        f.set(map, newSet);
    }

    /**
     * Verify that {@code informAdditionalUsage(TrackingMap)} merges the set of accessed keys
     * from the additional map into the current map.
     */
    @Test
    void informAdditionalUsageMergesKeys() {
        // primary map – we will access key "a"
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("a", 1);
        primary.put("b", 2);
        // marks "a" as used
        primary.get("a");
        // additional map – we will access keys "c" and "d"
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("c", 3);
        additional.put("d", 4);
        additional.get("c");
        // both count as usage
        additional.containsKey("d");
        // sanity check before merging
        Set<String> primaryUsedBefore = primary.keysUsed();
        Set<String> additionalUsedBefore = additional.keysUsed();
        assertEquals(Set.of("a"), primaryUsedBefore, "Primary should have only 'a' used");
        assertEquals(Set.of("c", "d"), additionalUsedBefore, "Additional should have 'c' and 'd' used");
        // merge usage information
        primary.informAdditionalUsage(additional);
        // after merging, primary should contain the union of both sets
        Set<String> primaryUsedAfter = primary.keysUsed();
        assertEquals(Set.of("a", "c", "d"), primaryUsedAfter, "Primary should contain the union of its own and additional used keys");
    }

    /**
     * If the additional map has no accessed keys, the original map's usage set must remain unchanged.
     */
    @Test
    void informAdditionalUsageWithEmptyAdditionalDoesNotChangeOriginal() {
        TrackingMap<String, String> primary = new TrackingMap<>(new HashMap<>());
        primary.put("x", "X");
        primary.put("y", "Y");
        // mark "x"
        primary.get("x");
        TrackingMap<String, String> additional = new TrackingMap<>(new HashMap<>());
        // never accessed
        additional.put("z", "Z");
        primary.informAdditionalUsage(additional);
        assertEquals(Set.of("x"), primary.keysUsed(), "Primary usage set should stay unchanged when additional has no used keys");
    }

    /**
     * Calling {@code informAdditionalUsage} with the same instance should not duplicate entries
     * because the underlying collection is a {@link java.util.Set}.
     */
    @Test
    void informAdditionalUsageWithSelfDoesNotDuplicate() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("k1", 10);
        map.put("k2", 20);
        map.get("k1");
        map.containsKey("k2");
        // invoke with itself
        map.informAdditionalUsage(map);
        // keysUsed should still contain exactly the two accessed keys
        assertEquals(Set.of("k1", "k2"), map.keysUsed(), "Self‑inform should not alter the set of used keys");
    }

    /**
     * Passing {@code null} as the additional map should result in a {@link NullPointerException}
     * (the method dereferences the argument immediately).
     */
    @Test
    void informAdditionalUsageNullArgumentThrowsNPE() {
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        map.put("a", 1);
        // Cast null to the specific overload to avoid ambiguity
        assertThrows(NullPointerException.class, () -> map.informAdditionalUsage((TrackingMap<String, Integer>) null), "Calling informAdditionalUsage(null) must throw NPE");
    }

    @ParameterizedTest
    @MethodSource("normalMergingProvider")
    void informAdditionalUsageMergesKeys_NormalScenarios(Map<String, Integer> primaryEntries, Set<String> primaryAccessed, Map<String, Integer> additionalEntries, Set<String> additionalAccessed, Set<String> expectedUnion) throws Exception {
        // ----- create primary TrackingMap and mark accessed keys -----
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>(primaryEntries));
        for (String k : primaryAccessed) {
            // use get() to mark usage (containsKey would also work)
            primary.get(k);
        }
        // ----- create additional TrackingMap and mark accessed keys -----
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>(additionalEntries));
        for (String k : additionalAccessed) {
            // mix get() and containsKey() to ensure both pathways are recorded
            if (k.hashCode() % 2 == 0) {
                additional.get(k);
            } else {
                additional.containsKey(k);
            }
        }
        // sanity checks before merging
        assertEquals(primaryAccessed, primary.keysUsed(), "Primary used keys before merge must match the prepared set");
        assertEquals(additionalAccessed, additional.keysUsed(), "Additional used keys before merge must match the prepared set");
        // ----- perform the merge -----
        primary.informAdditionalUsage(additional);
        // verify the union
        assertEquals(expectedUnion, primary.keysUsed(), "After merging, primary's used keys should be the union of both sets");
    }

    @Test
    void informAdditionalUsageWhenAdditionalReadKeysIsNullThrowsNPE() throws Exception {
        // primary map – normal initialisation
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("p", 1);
        // mark as used
        primary.get("p");
        // additional map – create normally then corrupt its readKeys via reflection
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("a", 10);
        // mark as used
        additional.get("a");
        // corrupt internal state
        setReadKeys(additional, null);
        // The method should throw NPE when trying to read additional.readKeys
        assertThrows(NullPointerException.class, () -> primary.informAdditionalUsage(additional), "If additional.readKeys is null, informAdditionalUsage should throw NPE");
    }

    @Test
    void informAdditionalUsageWhenThisReadKeysIsNullThrowsNPE() throws Exception {
        // primary map – corrupt its readKeys before invoking the method
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("p", 1);
        // mark as used
        primary.get("p");
        setReadKeys(primary, null);
        // additional map – normal
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("a", 10);
        additional.get("a");
        // Expect NPE because this.readKeys is null
        assertThrows(NullPointerException.class, () -> primary.informAdditionalUsage(additional), "If this.readKeys is null, informAdditionalUsage should throw NPE");
    }

    @Test
    void informAdditionalUsageWhenThisReadKeysIsUnmodifiableThrowsUOE() throws Exception {
        // primary map – make its readKeys unmodifiable
        TrackingMap<String, Integer> primary = new TrackingMap<>(new HashMap<>());
        primary.put("p1", 1);
        // mark as used
        primary.get("p1");
        // replace readKeys with an unmodifiable view
        Set<String> mutable = new HashSet<>(primary.keysUsed());
        Set<String> unmodifiable = Collections.unmodifiableSet(mutable);
        setReadKeys(primary, unmodifiable);
        // additional map – normal usage
        TrackingMap<String, Integer> additional = new TrackingMap<>(new HashMap<>());
        additional.put("a1", 10);
        additional.get("a1");
        // addAll on an unmodifiable set should throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> primary.informAdditionalUsage(additional), "When this.readKeys is unmodifiable, informAdditionalUsage should propagate UOE");
    }
}
