package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Convert;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class Converter_getSupportedConversions_2_Test {

    /**
     * Verifies that {@code addConversion(...)} validates its arguments and throws
     * an exception when any of them is {@code null}.
     */
    @Nested
    class InvalidAddConversionParameters {

        @Test
        void testAddConversionNullSource() {
            // Convert<T> has a single generic argument – the target type.
            Convert<Integer> conv = (from, c) -> 0;
            assertThrows(NullPointerException.class, () -> Converter.addConversion(null, Integer.class, conv), "Null source class should cause NullPointerException");
        }

        @Test
        void testAddConversionNullTarget() {
            Convert<Integer> conv = (from, c) -> 0;
            assertThrows(NullPointerException.class, () -> Converter.addConversion(Boolean.class, null, conv), "Null target class should cause NullPointerException");
        }

        @Test
        void testAddConversionNullFunction() {
            assertThrows(NullPointerException.class, () -> Converter.addConversion(Double.class, String.class, null), "Null conversion function should cause NullPointerException");
        }
    }

    /**
     * Verifies that {@link Converter#getSupportedConversions()} returns a non‑null,
     * non‑empty map whose keys and values are of the expected types.
     */
    @Test
    void testGetSupportedConversionsReturnsNonEmptyMap() {
        // given – nothing special to arrange; the static instance is already ready
        // when
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();
        // then
        assertNotNull(conversions, "The returned map must not be null");
        assertFalse(conversions.isEmpty(), "The map of supported conversions should contain entries");
        // Spot‑check a few entries to ensure the map structure is as documented.
        // We do not assert exact content because it may vary across JDK versions,
        // but we can assert that at least one key maps to a non‑empty set.
        boolean foundNonEmptyEntry = conversions.values().stream().anyMatch(set -> set != null && !set.isEmpty());
        assertTrue(foundNonEmptyEntry, "At least one source type should map to a non‑empty set of target types");
    }

    /**
     * Ensures that the map returned by {@code getSupportedConversions()} is effectively
     * read‑only from the caller's perspective. Attempting to modify it should result
     * in an {@link UnsupportedOperationException}.
     */
    @Test
    void testReturnedMapIsUnmodifiable() {
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();
        // The map itself should be unmodifiable.
        assertThrows(UnsupportedOperationException.class, () -> conversions.put("dummy", Set.of()));
        // Each value Set should also be unmodifiable.
        conversions.values().stream().filter(set -> set != null && !set.isEmpty()).findFirst().ifPresent(nonEmptySet -> assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.add("dummyTarget")));
    }

    /**
     * Adds a custom conversion (String → LocalDate) and verifies that the registry
     * reflects the new mapping.
     */
    @Test
    void testAddConversionUpdatesRegistry() {
        // Register a conversion from String to LocalDate.
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets, "Target set for java.lang.String must exist after registration");
        assertTrue(targets.contains(LocalDate.class.getName()), "The target set should now contain java.time.LocalDate");
    }

    /**
     * Registers the same conversion twice and ensures that the target set does not
     * contain duplicate entries and that no exception is thrown.
     */
    @Test
    void testAddConversionDuplicateNoDuplicateEntries() {
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        // First registration (may have been done in a previous test, but that's fine).
        Converter.addConversion(String.class, LocalDate.class, conversion);
        // Second registration – should be a no‑op regarding set size.
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        // The set must contain the entry exactly once.
        long count = targets.stream().filter(name -> name.equals(LocalDate.class.getName())).count();
        assertEquals(1, count, "Duplicate registration must not create duplicate entries");
    }

    /**
     * After a custom conversion is added, {@code isConversionSupportedFor(...)} must
     * report the conversion as supported, while an unknown pair must be reported as
     * unsupported.
     */
    @Test
    void testIsConversionSupportedForConsistency() {
        // Ensure the custom conversion is present.
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        assertTrue(Converter.isConversionSupportedFor(String.class, LocalDate.class), "Custom conversion should be reported as supported");
        assertFalse(Converter.isConversionSupportedFor(Integer.class, java.time.ZonedDateTime.class), "Unregistered conversion must be reported as unsupported");
    }

    /**
     * Validates that some well‑known default conversions are present in the map.
     */
    @Test
    void testDefaultConversionEntriesVerification() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // String → Integer
        Set<String> stringTargets = map.get(String.class.getName());
        assertNotNull(stringTargets, "String key must exist");
        assertTrue(stringTargets.contains(Integer.class.getName()), "String → Integer should be a default conversion");
        // Integer → String
        Set<String> intTargets = map.get(Integer.class.getName());
        assertNotNull(intTargets, "Integer key must exist");
        assertTrue(intTargets.contains(String.class.getName()), "Integer → String should be a default conversion");
        // All keys must be fully qualified class names (contain a dot).
        boolean allKeysQualified = map.keySet().stream().allMatch(k -> k != null && k.contains("."));
        assertTrue(allKeysQualified, "All map keys must be fully qualified class names");
    }

    /**
     * Checks that the map instance returned by successive calls is the same object.
     * This confirms that the accessor does not create a new map each time.
     */
    @Test
    void testReferenceStabilityAcrossCalls() {
        Map<String, Set<String>> first = Converter.getSupportedConversions();
        Map<String, Set<String>> second = Converter.getSupportedConversions();
        assertSame(first, second, "Consecutive calls should return the same Map instance");
    }

    /**
     * Captures a snapshot of the map, registers a new conversion and verifies that
     * the snapshot does not reflect the later change, while a fresh call does.
     */
    @Test
    void testSnapshotBehaviourAfterRegistration() {
        // Snapshot before registration.
        Map<String, Set<String>> before = Converter.getSupportedConversions();
        // Register new conversion.
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        // Fresh map after registration.
        Map<String, Set<String>> after = Converter.getSupportedConversions();
        // The fresh map must contain the new entry.
        assertTrue(after.get(String.class.getName()).contains(LocalDate.class.getName()), "After registration, the map must contain the new conversion");
        // The snapshot taken before registration must NOT contain the new entry.
        // (If the implementation returns a live view, this assertion will fail,
        //  indicating that the map is not a snapshot.)
        assertFalse(before.get(String.class.getName()).contains(LocalDate.class.getName()), "Snapshot taken before registration should not contain the new conversion");
    }

    /**
     * Guarantees that the registry never contains {@code null} keys or {@code null}
     * elements inside any target set.
     */
    @Test
    void testAbsenceOfNullKeysOrValues() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        // No null keys.
        assertFalse(map.containsKey(null), "The map must not contain a null key");
        // No null values or null elements inside the sets.
        for (Map.Entry<String, Set<String>> entry : map.entrySet()) {
            assertNotNull(entry.getKey(), "Map key must not be null");
            Set<String> targets = entry.getValue();
            assertNotNull(targets, "Target set must not be null for key: " + entry.getKey());
            assertFalse(targets.contains(null), "Target set must not contain null for key: " + entry.getKey());
        }
    }

    /**
     * Confirms that each value set returned by the map is immutable.
     */
    @Test
    void testImmutabilityOfValueSets() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        map.values().stream().filter(set -> set != null && !set.isEmpty()).findFirst().ifPresent(nonEmptySet -> assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.add("someNewTarget"), "Value set must be unmodifiable"));
    }
}
