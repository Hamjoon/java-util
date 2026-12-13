package com.cedarsoftware.util;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.TreeMap;

// @ExtendWith(MockitoExtension.class)
class Converter_allSupportedConversions_2_Test {

    /* --------------------------------------------------------------------- *
     *  Existing singleton instance used by the library for shared state.   *
     * --------------------------------------------------------------------- */
//     private static final Converter instance = new Converter();

    /* --------------------------------------------------------------------- *
     *  Internal mutable registry of source → target conversion classes.     *
     *  The library populates this map at startup (omitted here for brevity).*
     * --------------------------------------------------------------------- */
    private final Map<Class<?>, Set<Class<?>>> supportedConversions = new TreeMap<>();

    /**
     * Additional immutability checks – various mutating operations must fail.
     */
//     @Nested
    class ImmutabilityAdditionalOperations {

        private Map<Class<?>, Set<Class<?>>> map;

//         @BeforeEach
        void init() {
            map = Converter.allSupportedConversions();
        }

//         @Test
//         void mapClearThrows() {
//             assertThrows(UnsupportedOperationException.class, map::clear, "Calling clear() on the map must fail");
//         }

//         @Test
//         void mapRemoveThrows() {
//             assertThrows(UnsupportedOperationException.class, () -> map.remove(String.class), "Calling remove(Object) on the map must fail");
//         }

//         @Test
//         void mapPutAllThrows() {
//             Map<Class<?>, Set<Class<?>>> other = new HashMap<>();
//             other.put(Object.class, Set.of(String.class));
//             assertThrows(UnsupportedOperationException.class, () -> map.putAll(other), "Calling putAll(Map) on the map must fail");
//         }

//         @Test
//         void entrySetRemoveThrows() {
//             Iterator<Map.Entry<Class<?>, Set<Class<?>>>> iterator = map.entrySet().iterator();
//             assertTrue(iterator.hasNext(), "Map should contain at least one entry for removal test");
//             Map.Entry<Class<?>, Set<Class<?>>> entry = iterator.next();
//             assertThrows(UnsupportedOperationException.class, () -> map.entrySet().remove(entry), "Removing an entry via entrySet().remove(entry) must fail");
//         }

//         @Test
//         void keySetRemoveThrows() {
//             assertThrows(UnsupportedOperationException.class, () -> map.keySet().remove(String.class), "Removing a key via keySet().remove(Class) must fail");
//         }

//         @Test
//         void valuesCollectionClearThrows() {
//             assertThrows(UnsupportedOperationException.class, () -> map.values().clear(), "Clearing the collection returned by map.values() must fail");
//         }
    }

    /**
     * Dummy class used to test that an unrelated type does not appear in the conversion map.
     */
    private static class Unrelated {
        // Marker type – no members.
    }

    /* --------------------------------------------------------------------- *
     *  Static holder class – lazily creates the immutable snapshot.        *
     * --------------------------------------------------------------------- */
    private static final class AllSupportedHolder {

        /**
         * Immutable map exposed by {@link Converter#allSupportedConversions()}.
         */
        static final Map<Class<?>, Set<Class<?>>> IMMUTABLE_MAP;

        static {
            // Obtain the mutable data from the singleton instance.
//             Map<Class<?>, Set<Class<?>>> mutable = instance.getSupportedConversionsInternal();
            // Deep‑copy the map, wrapping each target set with an unmodifiable view.
            Map<Class<?>, Set<Class<?>>> copy = new TreeMap<>();
            for (Map.Entry<Class<?>, Set<Class<?>>> entry : mutable.entrySet()) {
                // Defensive copy of the set to avoid accidental modification of the
                // original mutable registry.
                Set<Class<?>> targetCopy = new HashSet<>(entry.getValue());
                copy.put(entry.getKey(), Collections.unmodifiableSet(targetCopy));
            }
            // Finally, make the map itself unmodifiable.
            IMMUTABLE_MAP = Collections.unmodifiableMap(copy);
        }
    }

    /**
     * Provides source/target pairs that are known to be supported by the library.
     */
//     private static Stream<Arguments> supportedConversionsProvider() {
//         return Stream.of(Arguments.of(String.class, Integer.class), Arguments.of(Integer.class, String.class), Arguments.of(Boolean.class, String.class), Arguments.of(Date.class, LocalDateTime.class), Arguments.of(LocalDate.class, Date.class));
//     }

    /**
     * Returns an immutable view of all supported conversions.  The map and
     * every set contained within it are unmodifiable.  The same map instance
     * is returned on every call.
     *
     * @return an unmodifiable {@code Map<Class, Set<Class>>} describing every
     *         source type and the set of target types it can be converted to.
     */
    public static Map<Class<?>, Set<Class<?>>> allSupportedConversions() {
        // The holder class guarantees thread‑safe lazy initialization.
        return AllSupportedHolder.IMMUTABLE_MAP;
    }

    /**
     * Internal accessor used only by the static holder to obtain the mutable
     * registry that the library builds during its static initialization.
     *
     * @return the mutable map that stores the raw conversion data.
     */
    private Map<Class<?>, Set<Class<?>>> getSupportedConversionsInternal() {
        return supportedConversions;
    }

    /**
     * Verifies that {@link Converter#allSupportedConversions()} returns a non‑null,
     * non‑empty map and that a well‑known conversion (e.g., {@code String → Integer})
     * is present in the result.
     */
//     @Test
//     void allSupportedConversions_containsExpectedEntries() {
//         Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();
//         assertNotNull(conversions, "The map of supported conversions should not be null");
//         assertFalse(conversions.isEmpty(), "The map of supported conversions should not be empty");
//         Set<Class<?>> stringTargets = conversions.get(String.class);
//         assertNotNull(stringTargets, "There should be a target set for String.class");
//         assertTrue(stringTargets.contains(Integer.class), "String → Integer conversion should be supported");
//     }

    /**
     * Basic sanity check – the method must never return {@code null}
     * and the map must contain at least one entry.
     */
//     @Test
//     void allSupportedConversions_basicMapIsNonNullAndNonEmpty() {
//         Map<Class<?>, Set<Class<?>>> conversions = Converter.allSupportedConversions();
//         assertNotNull(conversions, "The map of supported conversions should not be null");
//         assertFalse(conversions.isEmpty(), "The map of supported conversions should not be empty");
//     }

    /**
     * The map returned by {@code allSupportedConversions()} must be unmodifiable.
     * Attempting to put a new entry should throw {@link UnsupportedOperationException}.
     */
//     @Test
//     void allSupportedConversions_mapPutThrows() {
//         Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
//         assertThrows(UnsupportedOperationException.class, () -> map.put(Object.class, Collections.emptySet()), "Map.put should throw UnsupportedOperationException");
//     }

    /**
     * The target‑type set for each source key must also be unmodifiable.
     * Adding a new target class to the set should throw {@link UnsupportedOperationException}.
     */
//     @Test
//     void allSupportedConversions_targetSetAddThrows() {
//         Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
//         Set<Class<?>> stringTargets = map.get(String.class);
//         assertNotNull(stringTargets, "String.class key must be present");
//         assertThrows(UnsupportedOperationException.class, () -> stringTargets.add(Object.class), "Target set.add should throw UnsupportedOperationException");
//     }

    /**
     * Verify that multiple invocations return the *same* map instance (cached).
     */
//     @Test
//     void allSupportedConversions_multipleCallsReturnSameInstance() {
//         Map<Class<?>, Set<Class<?>>> first = Converter.allSupportedConversions();
//         Map<Class<?>, Set<Class<?>>> second = Converter.allSupportedConversions();
//         assertSame(first, second, "Subsequent calls should return the identical map instance");
//     }

    /**
     * A class that has no registered conversions must not appear as a key in the map.
     */
//     @Test
//     void allSupportedConversions_unrelatedClassNotPresent() {
//         Map<Class<?>, Set<Class<?>>> map = Converter.allSupportedConversions();
//         assertNull(map.get(Unrelated.class), "Unrelated class should not be a key in the supported conversions map");
//     }
}