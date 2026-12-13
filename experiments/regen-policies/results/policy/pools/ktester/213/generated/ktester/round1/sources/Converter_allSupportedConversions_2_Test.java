package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Convert;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.time.LocalDateTime;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Instant;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_2_Test {

    /**
     * Dummy class used only for the purpose of registering a custom conversion.
     */
    private static final class Dummy {

        private final String value;

        Dummy(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy dummy = (Dummy) o;
            return Objects.equals(value, dummy.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    @Test
    @DisplayName("allSupportedConversions() returns a non‑null, non‑empty map")
    void testAllSupportedConversionsIsNotNullOrEmpty() {
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();
        assertNotNull(conversions, "The returned map must not be null");
        assertFalse(conversions.isEmpty(), "The returned map must contain at least one conversion entry");
    }

    @Test
    @DisplayName("allSupportedConversions() includes conversion from String to Integer")
    void testContainsStringToIntegerConversion() {
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();
        // Verify that the source type String.class is present
        assertTrue(conversions.containsKey(String.class), "The map should contain an entry for source type String.class");
        Set<Class<?>> targets = conversions.get(String.class);
        assertNotNull(targets, "Target set for String.class must not be null");
        assertTrue(targets.contains(Integer.class), "String → Integer conversion should be supported");
    }

    @Test
    @DisplayName("Every source key maps to a non‑null, non‑empty target set")
    void testEverySourceHasNonEmptyTargetSet() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        for (Map.Entry<Class<?>, Set<Class<?>>> e : map.entrySet()) {
            assertNotNull(e.getKey(), "Map must not contain null keys");
            assertNotNull(e.getValue(), "Target set for key " + e.getKey() + " must not be null");
            assertFalse(e.getValue().isEmpty(), "Target set for key " + e.getKey() + " must contain at least one class");
        }
    }

    @Test
    @DisplayName("Map returned is a defensive snapshot – later modifications do not affect it")
    void testMapIsDefensiveSnapshot() {
        Map<Class<?>, Set<Class<?>>> snapshot1 = Converter.allSupportedConversions();
        // Attempt to modify the snapshot – it should either throw or be ignored.
        Executable putAttempt = () -> snapshot1.put(Dummy.class, Collections.emptySet());
        assertThrows(RuntimeException.class, putAttempt, "Modifying the returned map should throw an exception (unmodifiable view)");
        // Obtain a fresh map and ensure the dummy entry is still absent.
        Map<Class<?>, Set<Class<?>>> snapshot2 = Converter.allSupportedConversions();
        assertFalse(snapshot2.containsKey(Dummy.class), "Subsequent snapshots must not contain modifications made to previous snapshots");
    }

    @Test
    @DisplayName("Target sets are unmodifiable")
    void testTargetSetImmutability() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> stringTargets = map.get(String.class);
        assertNotNull(stringTargets, "String target set must exist");
        Executable addAttempt = () -> stringTargets.add(Dummy.class);
        assertThrows(RuntimeException.class, addAttempt, "Target set should be unmodifiable (add should throw)");
    }

    @Test
    @DisplayName("Entry set iterator removal is prohibited")
    void testEntrySetIteratorRemoval() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Iterator<Map.Entry<Class<?>, Set<Class<?>>>> it = map.entrySet().iterator();
        assertTrue(it.hasNext(), "Map must have at least one entry");
        // advance to first entry
        it.next();
        Executable removeAttempt = it::remove;
        assertThrows(RuntimeException.class, removeAttempt, "Iterator.remove() on entrySet should throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("Key set is immutable")
    void testKeySetImmutability() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> keySet = map.keySet();
        Executable removeAttempt = () -> keySet.remove(String.class);
        assertThrows(RuntimeException.class, removeAttempt, "Removing a key from the key set should throw UnsupportedOperationException");
        Executable clearAttempt = keySet::clear;
        assertThrows(RuntimeException.class, clearAttempt, "Clearing the key set should throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("addConversion updates the conversion map and predicate")
    void testAddConversionUpdatesMapAndPredicate() {
        // Register a new conversion: String -> Dummy
        Convert<Dummy> conversion = (src, conv) -> new Dummy((String) src);
        Converter.addConversion(String.class, Dummy.class, conversion);
        // Verify the map now contains the new target
        Map<Class<?>, Set<Class<?>>> mapAfter = Converter.allSupportedConversions();
        Set<Class<?>> targets = mapAfter.get(String.class);
        assertNotNull(targets, "String target set must still exist after adding conversion");
        assertTrue(targets.contains(Dummy.class), "String → Dummy conversion should be present after registration");
        // Verify the helper predicate reflects the new conversion
        assertTrue(Converter.isConversionSupportedFor(String.class, Dummy.class), "isConversionSupportedFor should report the newly added conversion");
    }

    @Test
    @DisplayName("Snapshot isolation – map taken before addConversion does not contain new entry")
    void testSnapshotIsolationAfterAddConversion() {
        // Snapshot before registration
        Map<Class<?>, Set<Class<?>>> before = Converter.allSupportedConversions();
        // Register a new conversion: String -> LocalDate (using built‑in parser)
        Convert<LocalDate> toDate = (src, conv) -> LocalDate.parse((CharSequence) src);
        Converter.addConversion(String.class, LocalDate.class, toDate);
        // Snapshot after registration
        Map<Class<?>, Set<Class<?>>> after = Converter.allSupportedConversions();
        // The 'before' snapshot must NOT contain the new target
        Set<Class<?>> beforeTargets = before.get(String.class);
        assertNotNull(beforeTargets, "String target set in first snapshot must exist");
        assertFalse(beforeTargets.contains(LocalDate.class), "First snapshot must not contain the newly added conversion");
        // The 'after' snapshot must contain it
        Set<Class<?>> afterTargets = after.get(String.class);
        assertNotNull(afterTargets, "String target set in second snapshot must exist");
        assertTrue(afterTargets.contains(LocalDate.class), "Second snapshot must contain the newly added conversion");
    }

    @Test
    @DisplayName("Two successive calls return distinct map instances with equal content")
    void testConsistentContentAcrossCalls() {
        Map<Class<?>, Set<Class<?>>> map1 = Converter.allSupportedConversions();
        Map<Class<?>, Set<Class<?>>> map2 = Converter.allSupportedConversions();
        assertNotSame(map1, map2, "Each call should return a new map instance");
        assertEquals(map1, map2, "Both maps must be deeply equal in content");
    }

    @Test
    @DisplayName("Default conversion table contains expected source types and at least one target each")
    void testDefaultConversionsPresence() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        // Expected source types (a representative subset)
        Class<?>[] expectedSources = { String.class, Integer.class, Boolean.class, Date.class, LocalDate.class, LocalDateTime.class, Instant.class, UUID.class };
        for (Class<?> src : expectedSources) {
            assertTrue(map.containsKey(src), "Default conversions should contain source type: " + src.getName());
            Set<Class<?>> targets = map.get(src);
            assertNotNull(targets, "Target set for " + src.getName() + " must not be null");
            assertFalse(targets.isEmpty(), "Target set for " + src.getName() + " must contain at least one conversion");
        }
        // Spot‑check a few concrete source→target pairs
        assertTrue(map.get(String.class).contains(Integer.class), "String → Integer should exist");
        assertTrue(map.get(String.class).contains(Double.class), "String → Double should exist");
        assertTrue(map.get(String.class).contains(Boolean.class), "String → Boolean should exist");
    }

    @Test
    @DisplayName("Returned map never contains null keys or null values")
    void testNoNullKeysOrValues() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        for (Map.Entry<Class<?>, Set<Class<?>>> entry : map.entrySet()) {
            assertNotNull(entry.getKey(), "Map must not contain a null key");
            assertNotNull(entry.getValue(), "Map must not contain a null value set for key " + entry.getKey());
        }
    }

    @ParameterizedTest(name = "Concurrent access with {0} threads")
    @ValueSource(ints = { 1, 5, 20, 50 })
    @DisplayName("allSupportedConversions() is thread‑safe under concurrent invocations")
    void testThreadSafetyStressMultipleCalls(int threadCount) throws InterruptedException, ExecutionException {
        final int iterationsPerThread = 500;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<Map<Class<?>, Set<Class<?>>>>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                Map<Class<?>, Set<Class<?>>> last = null;
                for (int j = 0; j < iterationsPerThread; j++) {
                    Map<Class<?>, Set<Class<?>>> current = Converter.allSupportedConversions();
                    if (last != null) {
                        // Ensure each call returns a fresh snapshot but with equal content
                        assertNotSame(last, current, "Each call must return a new map instance");
                        assertEquals(last, current, "Concurrent snapshots must be equal in content");
                    }
                    last = current;
                }
                return last;
            });
        }
        List<Future<Map<Class<?>, Set<Class<?>>>>> futures = executor.invokeAll(tasks);
        // Collect one reference map to compare against all others
        Map<Class<?>, Set<Class<?>>> reference = futures.get(0).get();
        for (Future<Map<Class<?>, Set<Class<?>>>> f : futures) {
            Map<Class<?>, Set<Class<?>>> result = f.get();
            assertEquals(reference, result, "All threads must see identical conversion data");
        }
        executor.shutdownNow();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not shut down cleanly");
    }

    @Test
    @DisplayName("Attempting to put a new entry into the returned map throws")
    void testMapKeyImmutability() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Executable putAttempt = () -> map.put(Dummy.class, Collections.singleton(Dummy.class));
        assertThrows(RuntimeException.class, putAttempt, "Map should be unmodifiable – put operation must throw");
    }

    @Test
    @DisplayName("Calling remove() on a target set throws")
    void testSetRemovalImmutability() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> targets = map.get(Integer.class);
        assertNotNull(targets, "Integer target set must exist");
        Executable removeAttempt = () -> targets.remove(String.class);
        assertThrows(RuntimeException.class, removeAttempt, "Target set removal should throw UnsupportedOperationException");
    }
}
