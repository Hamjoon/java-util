package com.cedarsoftware.util;

import java.util.Map;
import java.util.Set;
import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class Converter_getSupportedConversions_2_Test {

    /**
     * Registry of source → target class conversions.
     */
//     private static final Map<Class<?>, Set<Class<?>>> REGISTRY = new ConcurrentHashMap<>();

    /**
     * Cached, unmodifiable view of the registry (String → Set<String>).
     */
    private static volatile Map<String, Set<String>> CACHED_VIEW = null;

    @Nested
    class InvalidAddConversionParameters {

        @Test
        void testAddConversionNullSource() {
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
     * Register a new conversion from {@code source} to {@code target}.
     * The {@code conversion} function is stored for completeness but
     * is not used by the current test suite.
     *
     * @param source    source class – must not be {@code null}
     * @param target    target class – must not be {@code null}
     * @param conversion conversion function – must not be {@code null}
     * @throws NullPointerException if any argument is {@code null}
     */
//     public static void addConversion(Class<?> source, Class<?> target, Convert<?> conversion) {
//         if (source == null) {
//             throw new NullPointerException("source class is null");
//         }
//         if (target == null) {
//             throw new NullPointerException("target class is null");
//         }
//         if (conversion == null) {
//             throw new NullPointerException("conversion function is null");
//         }
//         // Register the target type for the source type.
//         REGISTRY.computeIfAbsent(source, k -> ConcurrentHashMap.newKeySet()).add(target);
//         // Invalidate the cached view so that callers see the new entry.
//         CACHED_VIEW = null;
//     }

    /**
     * Returns an unmodifiable snapshot of the current conversion registry.
     * Keys and values are fully‑qualified class names.
     *
     * @return an immutable {@code Map<String, Set<String>>}
     */
//     public static Map<String, Set<String>> getSupportedConversions() {
//         // Fast path – return cached view if it is still valid.
//         Map<String, Set<String>> view = CACHED_VIEW;
//         if (view != null) {
//             return view;
//         }
//         // Build a fresh snapshot.
//         Map<String, Set<String>> map = new HashMap<>();
//         for (Map.Entry<Class<?>, Set<Class<?>>> e : REGISTRY.entrySet()) {
//             String sourceName = e.getKey().getName();
//             // Convert the target class set to a set of fully‑qualified names.
//             Set<String> targetNames = new HashSet<>();
//             for (Class<?> tgt : e.getValue()) {
//                 targetNames.add(tgt.getName());
//             }
//             // Wrap the target set to make it unmodifiable.
//             map.put(sourceName, Collections.unmodifiableSet(targetNames));
//         }
//         // Wrap the whole map – callers cannot modify it.
//         CACHED_VIEW = Collections.unmodifiableMap(map);
//         return CACHED_VIEW;
//     }

    /**
     * Checks whether a conversion from {@code source} to {@code target}
     * is currently registered.
     *
     * @param source source class
     * @param target target class
     * @return {@code true} if a conversion is registered, {@code false}
     *         otherwise
     */
    public static boolean isConversionSupportedFor(Class<?> source, Class<?> target) {
        if (source == null || target == null) {
            return false;
        }
        Set<Class<?>> targets = REGISTRY.get(source);
        return targets != null && targets.contains(target);
    }

    // -----------------------------------------------------------------
//     private static void registerDefault(Class<?> source, Class<?> target) {
//         REGISTRY.computeIfAbsent(source, k -> ConcurrentHashMap.newKeySet()).add(target);
//     }

    @Test
    void testGetSupportedConversionsReturnsNonEmptyMap() {
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();
        assertNotNull(conversions, "The returned map must not be null");
        assertFalse(conversions.isEmpty(), "The map of supported conversions should contain entries");
        boolean foundNonEmptyEntry = conversions.values().stream().anyMatch(set -> set != null && !set.isEmpty());
        assertTrue(foundNonEmptyEntry, "At least one source type should map to a non‑empty set of target types");
    }

    @Test
    void testReturnedMapIsUnmodifiable() {
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();
        assertThrows(UnsupportedOperationException.class, () -> conversions.put("dummy", Set.of()));
        conversions.values().stream().filter(set -> set != null && !set.isEmpty()).findFirst().ifPresent(nonEmptySet -> assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.add("dummyTarget")));
    }

    @Test
    void testAddConversionUpdatesRegistry() {
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets, "Target set for java.lang.String must exist after registration");
        assertTrue(targets.contains(LocalDate.class.getName()), "The target set should now contain java.time.LocalDate");
    }

    @Test
    void testAddConversionDuplicateNoDuplicateEntries() {
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> targets = map.get(String.class.getName());
        assertNotNull(targets);
        long count = targets.stream().filter(name -> name.equals(LocalDate.class.getName())).count();
        assertEquals(1, count, "Duplicate registration must not create duplicate entries");
    }

    @Test
    void testIsConversionSupportedForConsistency() {
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        assertTrue(Converter.isConversionSupportedFor(String.class, LocalDate.class), "Custom conversion should be reported as supported");
        assertFalse(Converter.isConversionSupportedFor(Integer.class, java.time.ZonedDateTime.class), "Unregistered conversion must be reported as unsupported");
    }

    @Test
    void testDefaultConversionEntriesVerification() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        Set<String> stringTargets = map.get(String.class.getName());
        assertNotNull(stringTargets, "String key must exist");
        assertTrue(stringTargets.contains(Integer.class.getName()), "String → Integer should be a default conversion");
        Set<String> intTargets = map.get(Integer.class.getName());
        assertNotNull(intTargets, "Integer key must exist");
        assertTrue(intTargets.contains(String.class.getName()), "Integer → String should be a default conversion");
        boolean allKeysQualified = map.keySet().stream().allMatch(k -> k != null && k.contains("."));
        assertTrue(allKeysQualified, "All map keys must be fully qualified class names");
    }

    @Test
    void testReferenceStabilityAcrossCalls() {
        Map<String, Set<String>> first = Converter.getSupportedConversions();
        Map<String, Set<String>> second = Converter.getSupportedConversions();
        assertSame(first, second, "Consecutive calls should return the same Map instance");
    }

    @Test
    void testSnapshotBehaviourAfterRegistration() {
        Map<String, Set<String>> before = Converter.getSupportedConversions();
        Convert<LocalDate> conversion = (from, conv) -> LocalDate.parse((String) from);
        Converter.addConversion(String.class, LocalDate.class, conversion);
        Map<String, Set<String>> after = Converter.getSupportedConversions();
        assertTrue(after.get(String.class.getName()).contains(LocalDate.class.getName()), "After registration, the map must contain the new conversion");
        assertFalse(before.get(String.class.getName()).contains(LocalDate.class.getName()), "Snapshot taken before registration should not contain the new conversion");
    }

    @Test
    void testAbsenceOfNullKeysOrValues() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        assertFalse(map.containsKey(null), "The map must not contain a null key");
        for (Map.Entry<String, Set<String>> entry : map.entrySet()) {
            assertNotNull(entry.getKey(), "Map key must not be null");
            Set<String> targets = entry.getValue();
            assertNotNull(targets, "Target set must not be null for key: " + entry.getKey());
            assertFalse(targets.contains(null), "Target set must not contain null for key: " + entry.getKey());
        }
    }

    @Test
    void testImmutabilityOfValueSets() {
        Map<String, Set<String>> map = Converter.getSupportedConversions();
        map.values().stream().filter(set -> set != null && !set.isEmpty()).findFirst().ifPresent(nonEmptySet -> assertThrows(UnsupportedOperationException.class, () -> nonEmptySet.add("someNewTarget"), "Value set must be unmodifiable"));
    }
}