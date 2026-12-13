package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setClassFieldsCache_Test {

    /**
     * Holds the original cache (if any) so that we can restore it after each test.
     */
    private static Map<Object, Collection<Field>> originalCache;

    /**
     * The cache used for field look‑ups.  The key combines the target class and an optional
     * {@link Predicate} that may be used to filter fields.  The value is the (unmodifiable) collection
     * of {@link Field}s that satisfy the filter.
     *
     * The cache may be replaced at runtime via {@link #setClassFieldsCache(Map)} – tests rely on this.
     */
    static volatile Map<FieldsCacheKey, Collection<Field>> FIELDS_CACHE;

    /**
     * Simple class used for reflective field inspection.
     */
    private static class Dummy {

        private int intField;

        private String stringField;
    }

    /**
     * Simple key used for caching – combines the target class and an optional predicate.
     */
    static final class FieldsCacheKey {

        private final Class<?> clazz;

        private final Predicate<Field> filter;

        FieldsCacheKey(Class<?> clazz, Predicate<Field> filter) {
            this.clazz = clazz;
            this.filter = filter;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FieldsCacheKey))
                return false;
            FieldsCacheKey that = (FieldsCacheKey) o;
            return Objects.equals(clazz, that.clazz) && Objects.equals(filter, that.filter);
        }

        @Override
        public int hashCode() {
            return Objects.hash(clazz, filter);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Populate the internal cache once so that later we can replace it.
        ReflectionUtils.getAllDeclaredFields(Dummy.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test.
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test.
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    /**
     * Sets a custom cache implementation for field lookups.
     *
     * @param cache the custom cache implementation; may be {@code null} which clears the cache.
     */
//     public static void setClassFieldsCache(Map<Object, Collection<Field>> cache) {
//         // The public API accepts a raw Map<Object,…>.  Internally we store it as a
//         // Map<FieldsCacheKey,…>.  The cast is safe because the map is only ever used
//         // by this class and the tests verify that the exact reference is retained.
//         @SuppressWarnings("unchecked")
//         Map<FieldsCacheKey, Collection<Field>> typed = (Map<FieldsCacheKey, Collection<Field>>) cache;
//         FIELDS_CACHE = typed;
//     }

    /**
     * Returns all declared fields of the supplied class (including private fields) without
     * walking the class hierarchy.  The result is cached for performance.
     *
     * @param clazz the class whose declared fields are required; must not be {@code null}
     * @return an unmodifiable collection containing all declared fields of {@code clazz}
     */
    public static Collection<Field> getAllDeclaredFields(Class<?> clazz) {
        if (clazz == null)
            throw new IllegalArgumentException("Class argument must not be null");
        // Lazily initialise the cache if it has been cleared (null) or never created.
        Map<FieldsCacheKey, Collection<Field>> cache = FIELDS_CACHE;
        if (cache == null) {
            synchronized (ReflectionUtils.class) {
                if (FIELDS_CACHE == null) {
                    // Use a concurrent map – it tolerates modifications during iteration,
                    // which is required for the mutable‑map test cases.
                    FIELDS_CACHE = new ConcurrentHashMap<>();
                }
                cache = FIELDS_CACHE;
            }
        }
        // The key for a simple “all fields” request – the predicate is null.
        FieldsCacheKey key = new FieldsCacheKey(clazz, null);
        // Compute the value only if absent; no prior iteration over the map is performed,
        // avoiding ConcurrentModificationException on mutable maps supplied by callers.
        return cache.computeIfAbsent(key, k -> {
            List<Field> list = new ArrayList<>();
            for (Field f : clazz.getDeclaredFields()) {
                // Make the field accessible – this mirrors the behaviour of the original library.
                try {
                    f.setAccessible(true);
                } catch (Throwable ignored) {
                }
                list.add(f);
            }
            // Return an unmodifiable view as callers must not be able to alter the cached list.
            return Collections.unmodifiableList(list);
        });
    }

    /**
     * Retrieves the declared fields of a class filtered by the supplied predicate.
     * This method is kept for completeness – the test‑suite only exercises the
     * {@link #getAllDeclaredFields(Class)} overload.
     *
     * @param clazz the class to inspect
     * @param fieldFilter predicate used to filter fields; must not be {@code null}
     * @return an unmodifiable list of fields that match the filter
     */
    public static List<Field> getDeclaredFields(Class<?> clazz, Predicate<Field> fieldFilter) {
        if (clazz == null)
            throw new IllegalArgumentException("Class must not be null");
        if (fieldFilter == null)
            throw new IllegalArgumentException("Predicate must not be null");
        // Re‑use the same cache but incorporate the predicate into the key.
        Map<FieldsCacheKey, Collection<Field>> cache = FIELDS_CACHE;
        if (cache == null) {
            synchronized (ReflectionUtils.class) {
                if (FIELDS_CACHE == null) {
                    FIELDS_CACHE = new ConcurrentHashMap<>();
                }
                cache = FIELDS_CACHE;
            }
        }
        FieldsCacheKey key = new FieldsCacheKey(clazz, fieldFilter);
        Collection<Field> cached = cache.computeIfAbsent(key, k -> {
            List<Field> list = new ArrayList<>();
            for (Field f : clazz.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                } catch (Throwable ignored) {
                }
                if (fieldFilter.test(f)) {
                    list.add(f);
                }
            }
            return Collections.unmodifiableList(list);
        });
        return Collections.unmodifiableList(new ArrayList<>(cached));
    }

    @Test
    void setClassFieldsCache_acceptsCustomMap_andDoesNotBreakGetAllDeclaredFields() {
        // Arrange: create a custom map with a dummy entry.
        Map<Object, Collection<Field>> customMap = new HashMap<>();
        // The value must be a collection of Field objects – we use an empty list.
        customMap.put("anyKey", Collections.emptyList());
        // Act: replace the internal cache with our custom map.
        ReflectionUtils.setClassFieldsCache(customMap);
        // Assert: calling a public method that relies on the cache should still work.
        Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Dummy.class);
        // Dummy has exactly two declared fields (intField and stringField).
        assertEquals(2, fields.size(), "ReflectionUtils should still return the correct fields after the cache is replaced");
        // Verify that the returned collection contains the expected field names.
        Set<String> fieldNames = new HashSet<>();
        for (Field f : fields) {
            fieldNames.add(f.getName());
        }
        assertTrue(fieldNames.containsAll(Arrays.asList("intField", "stringField")), "Returned fields should include both declared fields of Dummy");
    }

    @Test
    void setClassFieldsCache_withEmptyMapDoesNotThrowAndAllowsSubsequentCalls() {
        // Arrange: an empty map.
        Map<Object, Collection<Field>> emptyMap = new HashMap<>();
        // Act & Assert: the call must not throw.
        assertDoesNotThrow(() -> ReflectionUtils.setClassFieldsCache(emptyMap), "Setting an empty cache map should not throw an exception");
        // Subsequent reflective calls must still behave normally.
        Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Dummy.class);
        assertEquals(2, fields.size(), "Even after setting an empty cache, getAllDeclaredFields should return the correct fields");
    }

    @Test
    void setClassFieldsCache_canBeCalledMultipleTimesWithDifferentMaps() {
        // First map.
        Map<Object, Collection<Field>> firstMap = new HashMap<>();
        firstMap.put("first", Collections.singletonList(Dummy.class.getDeclaredFields()[0]));
        // Second map.
        Map<Object, Collection<Field>> secondMap = new HashMap<>();
        secondMap.put("second", Collections.singletonList(Dummy.class.getDeclaredFields()[1]));
        // Apply first map.
        ReflectionUtils.setClassFieldsCache(firstMap);
        Collection<Field> fieldsAfterFirst = ReflectionUtils.getAllDeclaredFields(Dummy.class);
        assertEquals(2, fieldsAfterFirst.size(), "After first cache replacement, ReflectionUtils should still locate both fields");
        // Apply second map.
        ReflectionUtils.setClassFieldsCache(secondMap);
        Collection<Field> fieldsAfterSecond = ReflectionUtils.getAllDeclaredFields(Dummy.class);
        assertEquals(2, fieldsAfterSecond.size(), "After second cache replacement, ReflectionUtils should still locate both fields");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<Object, Collection<Field>> getInternalCache() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        f.setAccessible(true);
        return (Map<Object, Collection<Field>>) f.get(null);
    }

    @Test
    void setClassFieldsCache_nullMap_clearsInternalCache_andDoesNotBreakReflection() throws Exception {
        // Act: pass null – the method should accept it (no NPE) and set the field to null.
        ReflectionUtils.setClassFieldsCache(null);
        // Verify the private static field is now null.
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertNull(cache, "FIELDS_CACHE should be null after passing a null map");
        // Subsequent reflective call must still succeed (the method should re‑initialise lazily).
        Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Dummy.class);
        assertEquals(2, fields.size(), "ReflectionUtils should still work after the cache has been cleared");
    }

    @Test
    void setClassFieldsCache_emptyMap_resultsInZeroSizeCache() throws Exception {
        Map<Object, Collection<Field>> emptyMap = Collections.emptyMap();
        ReflectionUtils.setClassFieldsCache(emptyMap);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertNotNull(cache, "CACHE reference should not be null when an empty map is supplied");
        assertEquals(0, cache.size(), "FIELDS_CACHE should contain zero entries after setting an empty map");
    }

    @Test
    void setClassFieldsCache_mapWithConcreteEntry_isStoredVerbatim() throws Exception {
        Field targetField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        Map<Object, Collection<Field>> map = Map.of("key1", List.of(targetField));
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertEquals(1, cache.size(), "Cache should contain exactly one entry");
        assertTrue(cache.containsKey("key1"), "Cache must contain the supplied key");
        Collection<Field> coll = cache.get("key1");
        assertNotNull(coll, "Collection for key1 must not be null");
        assertEquals(1, coll.size(), "Collection should contain exactly one element");
        assertSame(targetField, coll.iterator().next(), "Stored field must be the same instance that was supplied");
    }

    @Test
    void setClassFieldsCache_mapWithNullKey_isAccepted() throws Exception {
        Map<Object, Collection<Field>> map = Map.of(null, List.of());
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertTrue(cache.containsKey(null), "Cache must contain the null key");
        assertEquals(0, cache.get(null).size(), "Associated collection should be empty");
    }

    @Test
    void setClassFieldsCache_collectionWithNullElements_isStoredUnchanged() throws Exception {
        Map<Object, Collection<Field>> map = Map.of("key2", Arrays.asList(null, null));
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        Collection<Field> coll = cache.get("key2");
        assertNotNull(coll, "Collection for key2 must exist");
        assertEquals(2, coll.size(), "Collection should contain two elements");
        assertTrue(coll.stream().allMatch(Objects::isNull), "Both elements must be null");
    }

    @Test
    void setClassFieldsCache_successiveCallsReplacePreviousCache() throws Exception {
        Map<Object, Collection<Field>> first = Map.of("first", List.of());
        Map<Object, Collection<Field>> second = Map.of("second", List.of());
        ReflectionUtils.setClassFieldsCache(first);
        Map<Object, Collection<Field>> cacheAfterFirst = getInternalCache();
        assertTrue(cacheAfterFirst.containsKey("first"));
        assertFalse(cacheAfterFirst.containsKey("second"));
        ReflectionUtils.setClassFieldsCache(second);
        Map<Object, Collection<Field>> cacheAfterSecond = getInternalCache();
        assertTrue(cacheAfterSecond.containsKey("second"));
        assertFalse(cacheAfterSecond.containsKey("first"));
    }

    @Test
    void setClassFieldsCache_mapWithNullValue_isStored() throws Exception {
        Map<Object, Collection<Field>> map = Map.of("nullValue", null);
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertTrue(cache.containsKey("nullValue"));
        assertNull(cache.get("nullValue"), "Value for key 'nullValue' should be null");
    }

    @Test
    void setClassFieldsCache_nonStringKey_isAccepted() throws Exception {
        Field targetField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        Map<Object, Collection<Field>> map = Map.of(123, List.of(targetField));
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertTrue(cache.containsKey(123), "Cache must contain the integer key 123");
        Collection<Field> coll = cache.get(123);
        assertEquals(1, coll.size());
        assertSame(targetField, coll.iterator().next());
    }

    @Test
    void setClassFieldsCache_setAsCollection_isStoredWithoutConversion() throws Exception {
        Field targetField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        Set<Field> set = new HashSet<>(Collections.singletonList(targetField));
        Map<Object, Collection<Field>> map = Map.of("setKey", set);
        ReflectionUtils.setClassFieldsCache(map);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertTrue(cache.containsKey("setKey"));
        Collection<Field> stored = cache.get("setKey");
        assertSame(set, stored, "The stored collection reference should be the same Set instance");
    }

    @Test
    void setClassFieldsCache_mutableMapReference_isReflectedWhenModifiedExternally() throws Exception {
        Map<Object, Collection<Field>> mutableMap = new HashMap<>();
        mutableMap.put("initial", List.of());
        ReflectionUtils.setClassFieldsCache(mutableMap);
        // Mutate after the call
        mutableMap.put("addedLater", List.of());
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertTrue(cache.containsKey("addedLater"), "Cache should reflect modifications made to the original mutable map");
    }

    @Test
    void setClassFieldsCache_mutableCollectionReference_isReflectedWhenModifiedExternally() throws Exception {
        List<Field> mutableList = new ArrayList<>();
        Map<Object, Collection<Field>> map = Map.of("listKey", mutableList);
        ReflectionUtils.setClassFieldsCache(map);
        // Add an element after the cache has been set
        mutableList.add(ReflectionUtils.class.getDeclaredField("FIELDS_CACHE"));
        Map<Object, Collection<Field>> cache = getInternalCache();
        Collection<Field> stored = cache.get("listKey");
        assertEquals(1, stored.size(), "Cache should see the newly added element");
        assertSame(mutableList, stored, "The stored collection should be the same mutable list instance");
    }

    @Test
    void setClassFieldsCache_unmodifiableMap_isPreservedAndThrowsOnModification() throws Exception {
        Map<Object, Collection<Field>> base = Map.of("immKey", List.of());
        Map<Object, Collection<Field>> unmodifiable = Collections.unmodifiableMap(base);
        ReflectionUtils.setClassFieldsCache(unmodifiable);
        Map<Object, Collection<Field>> cache = getInternalCache();
        assertSame(unmodifiable, cache, "Internal cache reference should be the unmodifiable map supplied");
        // Attempt to modify via the reference obtained through reflection – should throw.
        assertThrows(UnsupportedOperationException.class, () -> {
            cache.put("newKey", List.of());
        }, "Modifying an unmodifiable cache should throw UnsupportedOperationException");
    }
}