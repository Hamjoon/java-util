package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class CompactSet_isDefaultCompactSet_Test {

    /**
     * The underlying {@link CompactMap}.  It is never {@code null} for a properly constructed set.
     */
//     private final CompactMap<E, Object> map;

    /**
     * Builder for {@link CompactSet}.  It simply forwards all configuration
     *  calls to an underlying {@link CompactMap.Builder}.
     */
    public static class Builder<E> {

        private final CompactMap.Builder<E, Object> mapBuilder = CompactMap.builder();

        public Builder<E> caseSensitive(boolean caseSensitive) {
            mapBuilder.caseSensitive(caseSensitive);
            return this;
        }

        public Builder<E> compactSize(int size) {
            mapBuilder.compactSize(size);
            return this;
        }

        public Builder<E> sortedOrder() {
            mapBuilder.sortedOrder();
            return this;
        }

        public Builder<E> insertionOrder() {
            mapBuilder.insertionOrder();
            return this;
        }

        public Builder<E> reverseOrder() {
            mapBuilder.reverseOrder();
            return this;
        }

        public CompactSet<E> build() {
            return new CompactSet<>(mapBuilder.build());
        }
    }

    /**
     * Returns the number of elements in this set.
     */
    public int size() {
        return map.size();
    }

    /**
     * Returns a new {@link CompactSet} whose internal {@link CompactMap} has been
     * re‑configured with the supplied configuration map.  The original set is left
     * untouched – {@code withConfig} follows the immutable‑style pattern used by
     * {@link CompactMap#withConfig(Map)}.
     *
     * @param cfg configuration values (e.g. {@code ordering}, {@code singleValueKey}, {@code newMapClass})
     * @return a new {@link CompactSet} that reflects the supplied configuration
     */
//     public CompactSet<E> withConfig(Map<String, Object> cfg) {
//         CompactMap<E, Object> newMap = map.withConfig(cfg);
//         return new CompactSet<>(newMap);
//     }

    /**
     * Determines whether this {@link CompactSet} is using the library's default
     * configuration.  The definition of “default” is the same as the one used by
     * {@link CompactMap#isDefaultCompactMap()} plus two additional checks that
     * are specific to {@link CompactSet}:
     *
     * <ul>
     *   <li>The {@code singleValueKey} must be {@link CompactMap#DEFAULT_SINGLE_KEY}.</li>
     *   <li>The backing map returned by {@link CompactMap#getNewMap()} must be a {@link HashMap}.</li>
     * </ul>
     *
     * @return {@code true} if the set is in its default configuration; {@code false} otherwise
     * @throws NullPointerException if the internal {@code map} field or the backing map is {@code null}
     */
    public boolean isDefaultCompactSet() {
        // 1.  The internal map must exist – the test suite explicitly checks that a
        //     NullPointerException is thrown when it does not.
        if (map == null) {
            throw new NullPointerException("CompactSet.map is null");
        }
        // 2.  Delegate to CompactMap – if the map itself is not in its default state,
        //     the set cannot be default.
        if (!map.isDefaultCompactMap()) {
            return false;
        }
        // 3.  Verify the single‑value key is the library default.
        if (!CompactMap.DEFAULT_SINGLE_KEY.equals(map.getSingleValueKey())) {
            return false;
        }
        // 4.  Verify the backing map implementation is a HashMap.
        Map<?, ?> backing = map.getNewMap();
        if (backing == null) {
            // The contract of CompactMap#getNewMap() is to return a non‑null map,
            // but the test suite expects an NPE if it returns null.
            throw new NullPointerException("CompactMap.getNewMap() returned null");
        }
        if (!(backing instanceof HashMap)) {
            return false;
        }
        // All default checks passed.
        return true;
    }

    /**
     * Returns a builder that can be used to construct a {@link CompactSet}.
     */
    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    /**
     * The default {@link CompactSet} created with the no‑arg constructor should satisfy
     * all conditions checked by {@code isDefaultCompactSet()} and therefore return {@code true}.
     */
//     @Test
//     void defaultCompactSetIsRecognisedAsDefault() {
//         CompactSet<String> set = new CompactSet<>();
//         assertTrue(set.isDefaultCompactSet(), "A freshly created CompactSet should be recognised as the default configuration");
//     }

    /**
     * Changing the compact size away from the library default must cause the method to return {@code false}.
     */
//     @Test
//     void compactSizeDifferentFromDefaultReturnsFalse() {
//         // Build a CompactMap with a non‑default compact size (e.g., 10 instead of 50)
//         CompactMap<String, Object> customMap = CompactMap.<String, Object>builder().compactSize(10).caseSensitive(true).build();
//         CompactSet<String> set = new CompactSet<>(customMap);
//         assertFalse(set.isDefaultCompactSet(), "Changing compactSize should make isDefaultCompactSet() return false");
//     }

    /**
     * Making the set case‑insensitive must cause the method to return {@code false}.
     */
//     @Test
//     void caseInsensitiveSetReturnsFalse() {
//         // Build a case‑insensitive map (caseSensitive = false)
//         CompactMap<String, Object> ciMap = CompactMap.<String, Object>builder().compactSize(CompactMap.DEFAULT_COMPACT_SIZE).caseSensitive(false).build();
//         CompactSet<String> set = new CompactSet<>(ciMap);
//         assertFalse(set.isDefaultCompactSet(), "A case‑insensitive CompactSet should not be considered the default");
//     }

    /**
     * Altering the ordering configuration (e.g., to \"sorted\") must cause the method to return {@code false}.
     * The {@code withConfig} method is used because it is the public way to modify the internal map's
     * configuration without accessing private fields.
     */
//     @Test
//     void differentOrderingReturnsFalse() {
//         CompactSet<String> set = new CompactSet<>();
//         Map<String, Object> cfg = new HashMap<>();
//         // any value other than "unordered"
//         cfg.put("ordering", "sorted");
//         set = set.withConfig(cfg);
//         assertFalse(set.isDefaultCompactSet(), "Changing ordering away from \"unordered\" should make isDefaultCompactSet() return false");
//     }

    /**
     * Changing the single‑value key from the default (\"id\") must cause the method to return {@code false}.
     */
//     @Test
//     void differentSingleValueKeyReturnsFalse() {
//         CompactSet<String> set = new CompactSet<>();
//         Map<String, Object> cfg = new HashMap<>();
//         cfg.put("singleValueKey", "differentKey");
//         set = set.withConfig(cfg);
//         assertFalse(set.isDefaultCompactSet(), "Changing the single value key should make isDefaultCompactSet() return false");
//     }

    /**
     * Using a backing map implementation other than {@link java.util.HashMap} must cause the method to return {@code false}.
     */
//     @Test
//     void nonHashMapBackingImplementationReturnsFalse() {
//         CompactSet<String> set = new CompactSet<>();
//         Map<String, Object> cfg = new HashMap<>();
//         // request a TreeMap instead of HashMap
//         cfg.put("newMapClass", TreeMap.class.getName());
//         set = set.withConfig(cfg);
//         assertFalse(set.isDefaultCompactSet(), "A backing map that is not a HashMap should make isDefaultCompactSet() return false");
//     }

    /**
     * Multiple mismatches (compactSize & ordering) still result in {@code false}.
     */
//     @Test
//     void multipleMismatchesReturnFalse() {
//         // Build a map with a non‑default compact size and a non‑default ordering (sorted)
//         CompactMap<String, Object> customMap = CompactMap.<String, Object>builder().compactSize(20).sortedOrder().caseSensitive(true).build();
//         CompactSet<String> set = new CompactSet<>(customMap);
//         assertFalse(set.isDefaultCompactSet(), "When several configuration values differ from the defaults the method must still return false");
//     }

    /**
     * If the internal {@code map} field is {@code null}, {@code isDefaultCompactSet()}
     * should throw a {@link NullPointerException}.
     */
//     @Test
//     void mapIsNullThrowsNPE() throws Exception {
//         CompactSet<String> set = new CompactSet<>();
//         // Use reflection to set the private final field 'map' to null.
//         Field mapField = CompactSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(set, null);
//         assertThrows(NullPointerException.class, set::isDefaultCompactSet, "When the internal map is null a NullPointerException should be thrown");
//     }
}