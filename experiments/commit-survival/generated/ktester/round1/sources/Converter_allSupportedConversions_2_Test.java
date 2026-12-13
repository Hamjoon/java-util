package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_2_Test {

    /**
     * Additional immutability checks – various mutating operations must fail.
     */
    @Nested
    class ImmutabilityAdditionalOperations {

        private Map<Class<?>, Set<Class<?>>> map;

        @BeforeEach
        void init() {
            map = Converter.allSupportedConversions();
        }

        @Test
        void mapClearThrows() {
            assertThrows(UnsupportedOperationException.class,
                    map::clear,
                    "Calling clear() on the map must fail");
        }

        @Test
        void mapRemoveThrows() {
            assertThrows(UnsupportedOperationException.class,
                    () -> map.remove(String.class),
                    "Calling remove(Object) on the map must fail");
        }

        @Test
        void mapPutAllThrows() {
            Map<Class<?>, Set<Class<?>>> other = new HashMap<>();
            other.put(Object.class, Set.of(String.class));
            assertThrows(UnsupportedOperationException.class,
                    () -> map.putAll(other),
                    "Calling putAll(Map) on the map must fail");
        }

        @Test
        void entrySetRemoveThrows() {
            Iterator<Map.Entry<Class<?>, Set<Class<?>>>> iterator = map.entrySet().iterator();
            assertTrue(iterator.hasNext(), "Map should contain at least one entry for removal test");
            Map.Entry<Class<?>, Set<Class<?>>> entry = iterator.next();
            assertThrows(UnsupportedOperationException.class,
                    () -> map.entrySet().remove(entry),
                    "Removing an entry via entrySet().remove(entry) must fail");
        }

        @Test
        void keySetRemoveThrows() {
            assertThrows(UnsupportedOperationException.class,
                    () -> map.keySet().remove(String.class),
                    "Removing a key via keySet().remove(Class) must fail");
        }

        @Test
        void valuesCollectionClearThrows() {
            assertThrows(UnsupportedOperationException.class,
                    () -> map.values().clear(),
                    "Clearing the collection returned by map.values() must fail");
        }
    }

    /**
     * Dummy class used to test that an unrelated type does not appear in the conversion map.
     */
    private static class Unrelated {
        // Marker type – no members.
    }

    /**
     * Provides source/target pairs that are known to be supported by the library.
     */
    private static Stream<Arguments> supportedConversionsProvider() {
        return Stream.of(
                Arguments.of(String.class, Integer.class),
                Arguments.of(Integer.class, String.class),
                Arguments.of(Boolean.class, String.class),
                Arguments.of(Date.class, LocalDateTime.class),
                Arguments.of(LocalDate.class, Date.class)
        );
    }

    /**
     * Verifies that {@link Converter#allSupportedConversions()} returns a non‑null,
     * non‑empty map and that a well‑known conversion (e.g., {@code String → Integer})
     * is present in the result.
     */
    @Test
    void allSupportedConversions_containsExpectedEntries() {
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();

        assertNotNull(conversions, "The map of supported conversions should not be null");
        assertFalse(conversions.isEmpty(), "The map of supported conversions should not be empty");

        Set<Class<?>> stringTargets = conversions.get(String.class);
        assertNotNull(stringTargets, "There should be a target set for String.class");
        assertTrue(stringTargets.contains(Integer.class), "String → Integer conversion should be supported");
    }

    /**
     * Basic sanity check – the method must never return {@code null}
     * and the map must contain at least one entry.
     */
    @Test
    void allSupportedConversions_basicMapIsNonNullAndNonEmpty() {
        Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();
        assertNotNull(conversions, "The map of supported conversions should not be null");
        assertFalse(conversions.isEmpty(), "The map of supported conversions should not be empty");
    }

    /**
     * The map returned by {@code allSupportedConversions()} must be unmodifiable.
     * Attempting to put a new entry should throw {@link UnsupportedOperationException}.
     */
    @Test
    void allSupportedConversions_mapPutThrows() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertThrows(UnsupportedOperationException.class,
                () -> map.put(Object.class, Collections.emptySet()),
                "Map.put should throw UnsupportedOperationException");
    }

    /**
     * The target‑type set for each source key must also be unmodifiable.
     * Adding a new target class to the set should throw {@link UnsupportedOperationException}.
     */
    @Test
    void allSupportedConversions_targetSetAddThrows() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        Set<Class<?>> stringTargets = map.get(String.class);
        assertNotNull(stringTargets, "String.class key must be present");
        assertThrows(UnsupportedOperationException.class,
                () -> stringTargets.add(Object.class),
                "Target set.add should throw UnsupportedOperationException");
    }

    /**
     * Verify that multiple invocations return the *same* map instance (cached).
     */
    @Test
    void allSupportedConversions_multipleCallsReturnSameInstance() {
        Map<Class<?>, Set<Class<?>>> first = Converter.allSupportedConversions();
        Map<Class<?>, Set<Class<?>>> second = Converter.allSupportedConversions();
        assertSame(first, second, "Subsequent calls should return the identical map instance");
    }

    /**
     * A class that has no registered conversions must not appear as a key in the map.
     */
    @Test
    void allSupportedConversions_unrelatedClassNotPresent() {
        Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
        assertNull(map.get(Unrelated.class), "Unrelated class should not be a key in the supported conversions map");
    }
}