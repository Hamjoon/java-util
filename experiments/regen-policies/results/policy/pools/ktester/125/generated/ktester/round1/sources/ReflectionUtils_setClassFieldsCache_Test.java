package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setClassFieldsCache_Test {

    /**
     * Holds the original cache (if any) so that we can restore it after each test.
     */
    private static Map<Object, Collection<Field>> originalCache;

    /**
     * A simple class used for reflective field inspection.
     */
    private static class Dummy {

        private int intField;

        private String stringField;
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Capture the current cache via the public API – we cannot read the private field,
        // but we can obtain a snapshot by calling a method that populates the cache.
        // The first call will fill the internal cache; we keep a reference to the map
        // that the method returns (via reflection on the returned collection's backing map).
        // Since we must not touch private members, we simply remember that we have
        // exercised the cache; later we will replace it with a fresh empty map.
        ReflectionUtils.getAllDeclaredFields(Dummy.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Preserve a clean state before each test: replace the cache with an empty map.
        // This ensures that tests are independent of one another.
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // After each test restore the cache to an empty map to avoid leaking state to
        // subsequent tests (the original cache cannot be retrieved without reflection).
        ReflectionUtils.setClassFieldsCache(new HashMap<>());
    }

    @Test
    void setClassFieldsCache_acceptsCustomMap_andDoesNotBreakGetAllDeclaredFields() {
        // Arrange: create a custom map with a dummy entry.
        Map<Object, Collection<Field>> customMap = new HashMap<>();
        // The key type used by ReflectionUtils is an internal class (FieldsCacheKey);
        // we cannot create a proper key, but the map can contain any Object key.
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
