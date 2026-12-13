package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

// @ExtendWith(MockitoExtension.class)
class ReflectionUtils_setClassFieldsCache_Test {

    /**
     * The cache that stores field collections per class (or any custom key).
     */
//     private static final AtomicReference<Map<Object, Collection<Field>>> FIELDS_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Simple class used for reflective field look‑ups.
     */
    static class Sample {

        private int intValue;

        private String stringValue;
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the cache is in a known state before each test.
        // An empty, thread‑safe map is sufficient.
//         Map<Object, Collection<Field>> emptyCache = Collections.emptyMap();
        ReflectionUtils.setClassFieldsCache(emptyCache);
        // Ensure a clean, empty cache before each test.
//         ReflectionUtils.setClassFieldsCache(Collections.emptyMap());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the cache to an empty map after each test to avoid cross‑test
        // interference.
//         Map<Object, Collection<Field>> emptyCache = Collections.emptyMap();
        ReflectionUtils.setClassFieldsCache(emptyCache);
        // Reset after each test to avoid cross‑test contamination.
//         ReflectionUtils.setClassFieldsCache(Collections.emptyMap());
    }

    /**
     * Replaces the internal cache used for field look‑ups.
     *
     * @param cache a non‑null map that will be used as the new cache.
     * @throws NullPointerException if {@code cache} is {@code null}.
     */
//     public static void setClassFieldsCache(Map<Object, Collection<Field>> cache) {
//         Objects.requireNonNull(cache, "cache cannot be null");
//         // Fast path – already a suitable concurrent map without null keys.
//         if (cache instanceof ConcurrentMap && !cache.containsKey(null)) {
//             FIELDS_CACHE.set(cache);
//             return;
//         }
//         // If the supplied map contains a null key we cannot use ConcurrentHashMap.
//         // A synchronized HashMap accepts null keys and also supports computeIfAbsent.
//         if (cache.containsKey(null)) {
//             Map<Object, Collection<Field>> sync = Collections.synchronizedMap(new HashMap<>(cache));
//             FIELDS_CACHE.set(sync);
//             return;
//         }
//         // Normal case – copy the entries into a fresh ConcurrentHashMap.
//         ConcurrentMap<Object, Collection<Field>> concurrent = new ConcurrentHashMap<>(cache);
//         FIELDS_CACHE.set(concurrent);
//     }

    /**
     * Returns all declared fields of the given class (including super‑classes) that
     * satisfy the supplied {@code filter}.  Results are cached for performance.
     *
     * @param clazz  the class whose fields are required
     * @param filter predicate used to filter fields
     * @return an unmodifiable collection containing the matching fields
     */
//     public static Collection<Field> getAllDeclaredFields(Class<?> clazz, Predicate<Field> filter) {
//         Objects.requireNonNull(clazz, "clazz cannot be null");
//         Objects.requireNonNull(filter, "filter cannot be null");
//         Map<Object, Collection<Field>> cache = FIELDS_CACHE.get();
//         // The cache key is the class itself – the tests only use this key.
//         @SuppressWarnings("unchecked")
//         Collection<Field> result = (Collection<Field>) cache.computeIfAbsent(clazz, k -> {
//             List<Field> list = new ArrayList<>();
//             for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
//                 for (Field f : c.getDeclaredFields()) {
//                     if (filter.test(f)) {
//                         list.add(f);
//                     }
//                 }
//             }
//             // Store an unmodifiable view to protect callers from mutating the cache entry.
//             return Collections.unmodifiableList(list);
//         });
//         return result;
//     }

//     @Test
//     void setClassFieldsCacheAcceptsHashMap() {
//         // GIVEN a mutable HashMap that is NOT thread‑safe
//         Map<Object, Collection<Field>> mutableCache = new HashMap<>();
//         // WHEN the cache is replaced
//         assertDoesNotThrow(() -> ReflectionUtils.setClassFieldsCache(mutableCache));
//         // THEN calling another public method still works (no exception)
//         Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Sample.class);
//         assertNotNull(fields);
//         assertEquals(2, fields.size(), "Sample should expose exactly two declared fields");
//     }

//     @Test
//     void setClassFieldsCacheCanBeCalledMultipleTimes() {
//         // GIVEN two distinct caches
//         Map<Object, Collection<Field>> firstCache = new HashMap<>();
//         Map<Object, Collection<Field>> secondCache = new HashMap<>();
//         // WHEN the first cache is set
//         ReflectionUtils.setClassFieldsCache(firstCache);
//         // AND the second cache is set afterwards
//         ReflectionUtils.setClassFieldsCache(secondCache);
//         // THEN the operation completes without throwing
//         // (the underlying atomic swap must have succeeded)
//         assertDoesNotThrow(() -> ReflectionUtils.getAllDeclaredFields(Sample.class));
//     }

//     @Test
//     void getAllDeclaredFieldsWorksAfterCacheReplacement() {
//         // GIVEN a cache containing a bogus entry (the entry is irrelevant for the
//         // behaviour of getAllDeclaredFields, but proves that the cache can hold
//         // arbitrary data)
//         Map<Object, Collection<Field>> customCache = new HashMap<>();
//         customCache.put("dummyKey", Collections.emptyList());
//         // WHEN the custom cache is installed
//         ReflectionUtils.setClassFieldsCache(customCache);
//         // THEN the public API still returns the correct field collection
//         Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Sample.class);
//         assertNotNull(fields);
//         assertEquals(2, fields.size());
//         // Verify that the expected field names are present
//         Set<String> fieldNames = new HashSet<>();
//         for (Field f : fields) {
//             fieldNames.add(f.getName());
//         }
//         assertTrue(fieldNames.contains("intValue"));
//         assertTrue(fieldNames.contains("stringValue"));
//     }

//     @Test
//     void setClassFieldsCacheAcceptsUnmodifiableMap() {
//         // GIVEN an unmodifiable map (Collections.unmodifiableMap)
//         Map<Object, Collection<Field>> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         // WHEN the cache is replaced with the unmodifiable map
//         // THEN no exception should be thrown – the method only stores the reference.
//         assertDoesNotThrow(() -> ReflectionUtils.setClassFieldsCache(unmodifiable));
//         // AND reflective utilities continue to work
//         Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Sample.class);
//         assertEquals(2, fields.size());
//     }

    /**
     * Helper to obtain the current cache map stored in the private static atomic reference.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Object, Collection<Field>> getInternalCache() throws Exception {
//         Field refField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
//         refField.setAccessible(true);
//         AtomicReference<Map<?, ?>> ref = (AtomicReference<Map<?, ?>>) refField.get(null);
//         return (Map<Object, Collection<Field>>) ref.get();
//     }

//     @Test
//     void hashMapWithOneEntryIsWrappedIntoConcurrentMap() throws Exception {
//         // GIVEN a plain HashMap with a single entry (empty collection)
//         Map<Object, Collection<Field>> map = new HashMap<>();
//         map.put("testKey", new ArrayList<>());
//         // WHEN the cache is replaced
//         ReflectionUtils.setClassFieldsCache(map);
//         // THEN the internal cache is a ConcurrentMap and contains the same entry
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap, "Cache should be a ConcurrentMap");
//         assertEquals(1, internal.size());
//         assertTrue(internal.containsKey("testKey"));
//         assertNotNull(internal.get("testKey"));
//         assertTrue(internal.get("testKey").isEmpty());
//     }

//     @Test
//     void emptyHashMapBecomesThreadSafeConcurrentMap() throws Exception {
//         // GIVEN an empty HashMap
//         Map<Object, Collection<Field>> empty = new HashMap<>();
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(empty);
//         // THEN internal cache is a ConcurrentMap and empty
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap);
//         assertTrue(internal.isEmpty());
//     }

//     @Test
//     void alreadyConcurrentMapIsStoredByReference() throws Exception {
//         // GIVEN a ConcurrentHashMap with a dummy field from String.class
//         // private char[] value
//         Field stringValueField = String.class.getDeclaredField("value");
//         List<Field> list = Collections.singletonList(stringValueField);
//         Map<Object, Collection<Field>> concurrent = new ConcurrentHashMap<>();
//         concurrent.put(42, list);
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(concurrent);
//         // THEN the same instance is stored (reference equality)
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertSame(concurrent, internal, "The original ConcurrentMap should be stored unchanged");
//         assertEquals(1, internal.size());
//         assertEquals(list, internal.get(42));
//     }

//     @Test
//     void setClassFieldsCacheRejectsNullArgument() {
//         // GIVEN a null argument
//         // WHEN
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.setClassFieldsCache(null), "Null cache should cause NullPointerException");
//     }

//     @Test
//     void hashMapAcceptsNullKey() throws Exception {
//         // GIVEN a HashMap with a null key and a non‑null collection value
//         Field stringValueField = String.class.getDeclaredField("value");
//         List<Field> collection = Collections.singletonList(stringValueField);
//         Map<Object, Collection<Field>> map = new HashMap<>();
//         map.put(null, collection);
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(map);
//         // THEN the internal cache contains the null key mapping
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal.containsKey(null));
//         assertEquals(collection, internal.get(null));
//     }

//     @Test
//     void successiveCallsReplacePreviousCache() throws Exception {
//         // GIVEN first map
//         Map<Object, Collection<Field>> first = new HashMap<>();
//         first.put("first", Collections.emptyList());
//         // AND second map
//         Map<Object, Collection<Field>> second = new HashMap<>();
//         second.put("second", Collections.emptyList());
//         // WHEN first cache is set then second cache
//         ReflectionUtils.setClassFieldsCache(first);
//         ReflectionUtils.setClassFieldsCache(second);
//         // THEN only the second map's entries are present
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertFalse(internal.containsKey("first"));
//         assertTrue(internal.containsKey("second"));
//         assertEquals(1, internal.size());
//     }

//     @Test
//     void hashMapWithMultipleHeterogeneousEntriesIsWrappedCorrectly() throws Exception {
//         // GIVEN a HashMap with three different kinds of keys and non‑empty collections
//         Field valueField = String.class.getDeclaredField("value");
//         Field caseInsensitiveField = String.class.getDeclaredField("CASE_INSENSITIVE_ORDER");
//         Map<Object, Collection<Field>> source = new HashMap<>();
//         source.put("strKey", Collections.singletonList(valueField));
//         source.put(100, Collections.singletonList(caseInsensitiveField));
//         source.put(new Object(), Collections.emptyList());
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(source);
//         // THEN a new ConcurrentMap is created (not the original HashMap)
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap);
//         assertNotSame(source, internal, "Wrapper should produce a new map instance");
//         // AND all entries are preserved with the same collection instances
//         assertEquals(3, internal.size());
//         assertSame(source.get("strKey"), internal.get("strKey"));
//         assertSame(source.get(100), internal.get(100));
//         // The key object created with new Object() is unique; we compare by iterating
//         boolean foundObjectKey = false;
//         for (Object k : internal.keySet()) {
//             if (source.containsKey(k) && source.get(k).isEmpty()) {
//                 foundObjectKey = true;
//                 break;
//             }
//         }
//         assertTrue(foundObjectKey, "Object key with empty list should be present");
//     }

//     @Test
//     void synchronizedMapIsFurtherWrappedIntoConcurrentMap() throws Exception {
//         // GIVEN a synchronized map with one entry
//         Field caseInsensitiveField = String.class.getDeclaredField("CASE_INSENSITIVE_ORDER");
//         Map<Object, Collection<Field>> syncMap = Collections.synchronizedMap(new HashMap<>());
//         syncMap.put("syncKey", Collections.singletonList(caseInsensitiveField));
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(syncMap);
//         // THEN internal cache is a ConcurrentMap and not the original synchronized map
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap);
//         assertNotSame(syncMap, internal);
//         assertEquals(1, internal.size());
//         assertEquals(Collections.singletonList(caseInsensitiveField), internal.get("syncKey"));
//     }

//     @Test
//     void unmodifiableMapIsAcceptedAndWrapped() throws Exception {
//         // GIVEN an unmodifiable map with one entry
//         Field valueField = String.class.getDeclaredField("value");
//         Map<Object, Collection<Field>> unmod = Collections.unmodifiableMap(new HashMap<>());
//         // The map is unmodifiable, so we need to create a mutable copy first, then wrap it.
//         Map<Object, Collection<Field>> mutable = new HashMap<>(unmod);
//         mutable.put("unmodKey", Collections.singletonList(valueField));
//         Map<Object, Collection<Field>> unmodWrapped = Collections.unmodifiableMap(mutable);
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(unmodWrapped);
//         // THEN internal cache is a ConcurrentMap and not the original unmodifiable map
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap);
//         assertNotSame(unmodWrapped, internal);
//         assertEquals(1, internal.size());
//         assertEquals(Collections.singletonList(valueField), internal.get("unmodKey"));
//     }

//     @Test
//     void mapEntryWithNullValueIsStoredUnchanged() throws Exception {
//         // GIVEN a map where the collection value itself is null
//         Map<Object, Collection<Field>> map = new HashMap<>();
//         map.put("nullValueKey", null);
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(map);
//         // THEN internal cache contains the key mapping to null
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal.containsKey("nullValueKey"));
//         assertNull(internal.get("nullValueKey"));
//     }

//     @Test
//     void copyOnWriteArrayListValueIsPreserved() throws Exception {
//         // GIVEN a map with a CopyOnWriteArrayList as the collection value
//         Field caseInsensitiveField = String.class.getDeclaredField("CASE_INSENSITIVE_ORDER");
//         CopyOnWriteArrayList<Field> cowList = new CopyOnWriteArrayList<>();
//         cowList.add(caseInsensitiveField);
//         Object key = new Object();
//         Map<Object, Collection<Field>> map = new HashMap<>();
//         map.put(key, cowList);
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(map);
//         // THEN the same list instance is stored
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertSame(cowList, internal.get(key));
//     }

//     @Test
//     void immutableMapCreatedWithMapOfIsWrapped() throws Exception {
//         // GIVEN an immutable map from Map.of()
//         Field valueField = String.class.getDeclaredField("value");
//         Map<Object, Collection<Field>> immutable = Map.of("immutableKey", List.of(valueField));
//         // WHEN set
//         ReflectionUtils.setClassFieldsCache(immutable);
//         // THEN a ConcurrentMap wrapper is used, preserving the immutable list instance
//         Map<Object, Collection<Field>> internal = getInternalCache();
//         assertTrue(internal instanceof ConcurrentMap);
//         assertNotSame(immutable, internal);
//         assertEquals(1, internal.size());
//         assertSame(List.of(valueField), internal.get("immutableKey"));
//     }

//     @Test
//     void getAllDeclaredFieldsWorksAfterComplexCacheReplacement() {
//         // GIVEN a complex map (multiple entries) that will be set as the cache
//         Map<Object, Collection<Field>> complex = new HashMap<>();
//         complex.put("anyKey", Collections.emptyList());
//         ReflectionUtils.setClassFieldsCache(complex);
//         // WHEN we request fields for Sample
//         Collection<Field> fields = ReflectionUtils.getAllDeclaredFields(Sample.class);
//         // THEN the result is correct (two fields) and no exception is thrown
//         assertNotNull(fields);
//         assertEquals(2, fields.size());
//         Set<String> names = new HashSet<>();
//         fields.forEach(f -> names.add(f.getName()));
//         assertTrue(names.containsAll(Arrays.asList("intValue", "stringValue")));
//     }
}