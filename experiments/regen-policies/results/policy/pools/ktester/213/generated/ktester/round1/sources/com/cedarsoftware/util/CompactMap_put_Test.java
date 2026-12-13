package com.cedarsoftware.util;

import java.util.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_put_Test {

    private CompactMap<String, Object> map;

    protected static final Object EMPTY_MAP = new Object();

    protected Object val = EMPTY_MAP;

    protected class CompactMapEntry {

        K key;

        V value;

        CompactMapEntry(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<String, Object>() {

            @Override
            protected int compactSize() {
                // transition to backing map after 3 entries
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                // deterministic iteration order
                return new LinkedHashMap<>();
            }

            @Override
            protected String getSingleValueKey() {
                // the special key for single‑value optimisation
                return "id";
            }

            @Override
            protected boolean isCaseInsensitive() {
                // default case‑sensitive; overridden only in specific tests
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    private static Object getInternalVal(CompactMap<?, ?> m) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            return f.get(m);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void setInternalVal(CompactMap<?, ?> m, Object value) {
        try {
            Field f = CompactMap.class.getDeclaredField("val");
            f.setAccessible(true);
            f.set(m, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    protected abstract int compactSize();

    protected abstract Map<K, V> getNewMap();

    protected abstract String getSingleValueKey();

    protected abstract boolean isCaseInsensitive();

    private V handleEmptyPut(K key, V value) {
        boolean keyMatches = keyMatchesSingleValueKey(key);
        boolean valueIsMapOrArray = (value instanceof Map) || (value instanceof Object[]);
        if (keyMatches && !valueIsMapOrArray) {
            val = value;
            return null;
        }
        val = new CompactMapEntry(key, value);
        return null;
    }

    private V handleSingleEntryPut(CompactMapEntry entry, K key, V value) {
        if (keysEqual(entry.key, key)) {
            V old = entry.value;
            entry.value = value;
            return old;
        }
        Object[] arr = new Object[4];
        arr[0] = entry.key;
        arr[1] = entry.value;
        arr[2] = key;
        arr[3] = value;
        val = arr;
        return null;
    }

    private V handleCompactArrayPut(Object[] arr, K key, V value) {
        if (arr.length % 2 != 0)
            throw new ArrayIndexOutOfBoundsException("Corrupted compact array");
        for (int i = 0; i < arr.length; i += 2) {
            if (keysEqual(arr[i], key)) {
                @SuppressWarnings("unchecked")
                V old = (V) arr[i + 1];
                arr[i + 1] = value;
                return old;
            }
        }
        int currentEntries = arr.length / 2;
        if (currentEntries < compactSize()) {
            Object[] newArr = Arrays.copyOf(arr, arr.length + 2);
            newArr[arr.length] = key;
            newArr[arr.length + 1] = value;
            val = newArr;
            return null;
        } else {
            Map<K, V> map = getNewMap();
            for (int i = 0; i < arr.length; i += 2) {
                @SuppressWarnings("unchecked")
                K k = (K) arr[i];
                @SuppressWarnings("unchecked")
                V v = (V) arr[i + 1];
                map.put(k, v);
            }
            map.put(key, value);
            val = map;
            return null;
        }
    }

    private boolean keyMatchesSingleValueKey(Object key) {
        if (key == null)
            return false;
        String svk = getSingleValueKey();
        if (svk == null)
            return false;
        if (isCaseInsensitive() && key instanceof String)
            return svk.equalsIgnoreCase((String) key);
        return svk.equals(key);
    }

    private boolean keysEqual(Object a, Object b) {
        if (a == b)
            return true;
        if (a == null || b == null)
            return false;
        if (isCaseInsensitive() && a instanceof String && b instanceof String)
            return ((String) a).equalsIgnoreCase((String) b);
        return a.equals(b);
    }

    @Test
    void putIntoEmptyMap_optimisedSingleValueKey() {
        assertTrue(map.isEmpty());
        // first put returns null
        assertNull(map.put("id", 42));
        assertEquals(1, map.size());
        assertEquals(42, map.get("id"));
    }

    @Test
    void putIntoEmptyMap_createsEntry() {
        assertTrue(map.isEmpty());
        assertNull(map.put("name", "Alice"));
        assertEquals(1, map.size());
        assertEquals("Alice", map.get("name"));
    }

    @Test
    void putWhenSingleEntryOverwrite_returnsOldValue() {
        // first insertion
        map.put("name", "Alice");
        // overwrite
        Object old = map.put("name", "Bob");
        assertEquals("Alice", old);
        assertEquals(1, map.size());
        assertEquals("Bob", map.get("name"));
    }

    @Test
    void putWhenSingleEntryAddsSecondKey_transitionsToCompactArray() {
        // single entry
        map.put("name", "Alice");
        // second distinct key
        assertNull(map.put("age", 30));
        assertEquals(2, map.size());
        assertEquals("Alice", map.get("name"));
        assertEquals(30, map.get("age"));
    }

    @Test
    void putWhenCompactArrayExceedsSize_transitionsToBackingMap() {
        // Fill up to the compact size (3)
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertEquals(3, map.size());
        // Adding the fourth entry forces a transition to the backing map
        map.put("k4", "v4");
        assertEquals(4, map.size());
        // Verify all entries are present
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
        assertEquals("v3", map.get("k3"));
        assertEquals("v4", map.get("k4"));
    }

    @Test
    void putMapValueDoesNotUseSingleValueOptimisation() {
        Map<String, Integer> inner = Map.of("a", 1);
        // key matches singleValueKey but value is a Map
        assertNull(map.put("id", inner));
        assertEquals(1, map.size());
        assertSame(inner, map.get("id"));
    }

    @Test
    void putArrayValueDoesNotUseSingleValueOptimisation() {
        Object[] array = new Object[] { "x", "y" };
        assertNull(map.put("id", array));
        assertEquals(1, map.size());
        assertSame(array, map.get("id"));
    }

    @Test
    void emptyMapState_directSingleValueStorage() throws Exception {
        assertTrue(map.isEmpty());
        assertNull(map.put("id", "singleValue"));
        assertEquals(1, map.size());
        // internal `val` should now be the raw value, not a CompactMapEntry nor a Map
        Object internal = getInternalVal(map);
        assertEquals("singleValue", internal);
    }

    @Test
    void emptyMapState_createsCompactMapEntry() throws Exception {
        assertTrue(map.isEmpty());
        assertNull(map.put("foo", 123));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof CompactMap.CompactMapEntry, "val should be a CompactMapEntry");
        // Use reflection to inspect the entry's fields
        Field keyField = internal.getClass().getDeclaredField("key");
        Field valueField = internal.getClass().getDeclaredField("value");
        keyField.setAccessible(true);
        valueField.setAccessible(true);
        assertEquals("foo", keyField.get(internal));
        assertEquals(123, valueField.get(internal));
    }

    @Test
    void backingMapState_putNewKeyDelegatesToMap() throws Exception {
        // Prepare a backing map via reflection
        Map<String, Object> backing = new LinkedHashMap<>();
        backing.put("a", 1);
        setInternalVal(map, backing);
        // Insert a new key
        assertNull(map.put("b", 2));
        assertEquals(2, map.size());
        assertEquals(1, backing.get("a"));
        assertEquals(2, backing.get("b"));
    }

    @Test
    void backingMapState_putOverwriteReturnsOldValue() throws Exception {
        Map<String, Object> backing = new LinkedHashMap<>();
        backing.put("a", 1);
        setInternalVal(map, backing);
        Object old = map.put("a", 10);
        assertEquals(1, old);
        assertEquals(10, backing.get("a"));
    }

    @Test
    void compactArrayState_firstInsertion() throws Exception {
        // Simulate an empty compact array (length 0)
        setInternalVal(map, new Object[0]);
        assertNull(map.put("k1", "v1"));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Object[], "val should be an Object[]");
        Object[] arr = (Object[]) internal;
        assertEquals(2, arr.length);
        assertEquals("k1", arr[0]);
        assertEquals("v1", arr[1]);
    }

    @Test
    void compactArrayState_overwriteExistingKey() throws Exception {
        // Initialise compact array with one entry
        setInternalVal(map, new Object[] { "k1", "v1" });
        Object old = map.put("k1", "v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k1"));
    }

    @Test
    void singleEntryState_transitionToCompactArray() throws Exception {
        // First insertion creates a CompactMapEntry (single entry state)
        map.put("foo", "bar");
        Object before = getInternalVal(map);
        assertTrue(before instanceof CompactMap.CompactMapEntry);
        // Adding a different key should convert the internal representation to an Object[]
        assertNull(map.put("baz", "qux"));
        assertEquals(2, map.size());
        Object after = getInternalVal(map);
        assertTrue(after instanceof Object[], "val should be converted to Object[]");
        Object[] arr = (Object[]) after;
        // order is not guaranteed, but both pairs must be present
        List<Object> list = Arrays.asList(arr);
        assertTrue(list.containsAll(Arrays.asList("foo", "bar", "baz", "qux")));
    }

    @Test
    void emptyMapState_singleValueKeyWithMapValueFallsBack() throws Exception {
        Map<String, Integer> inner = new HashMap<>();
        assertNull(map.put("id", inner));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof CompactMap.CompactMapEntry);
        // Verify the entry holds the Map as its value
        Field valueField = internal.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        assertSame(inner, valueField.get(internal));
    }

    @Test
    void emptyMapState_singleValueKeyWithArrayValueFallsBack() throws Exception {
        Object[] array = new Object[0];
        assertNull(map.put("id", array));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof CompactMap.CompactMapEntry);
        Field valueField = internal.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        assertSame(array, valueField.get(internal));
    }

    @Test
    void singleEntryState_overwriteExistingKey() throws Exception {
        // creates CompactMapEntry
        map.put("foo", "bar");
        Object old = map.put("foo", "newBar");
        assertEquals("bar", old);
        assertEquals("newBar", map.get("foo"));
    }

    @Test
    void singleEntryState_overwriteWithNullValue() throws Exception {
        map.put("foo", "newBar");
        Object old = map.put("foo", null);
        assertEquals("newBar", old);
        assertNull(map.get("foo"));
    }

    @Test
    void compactArrayState_exceedsCompactSize_promotesToBackingMap() throws Exception {
        // Fill up to the configured compactSize (3)
        map.put("k1", "v1");
        map.put("k2", "v2");
        map.put("k3", "v3");
        assertTrue(getInternalVal(map) instanceof Object[], "Should be in compact array state");
        // Adding the fourth entry triggers promotion to a Map
        map.put("k4", "v4");
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof Map, "val should be a Map after promotion");
        @SuppressWarnings("unchecked")
        Map<String, String> backing = (Map<String, String>) internal;
        assertEquals(4, backing.size());
        assertEquals("v1", backing.get("k1"));
        assertEquals("v2", backing.get("k2"));
        assertEquals("v3", backing.get("k3"));
        assertEquals("v4", backing.get("k4"));
    }

    @Test
    void emptyMapState_nullKeyCreatesEntry() throws Exception {
        assertNull(map.put(null, "someValue"));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof CompactMap.CompactMapEntry);
        Field keyField = internal.getClass().getDeclaredField("key");
        keyField.setAccessible(true);
        assertNull(keyField.get(internal));
    }

    @Test
    void emptyMapState_nullValueCreatesEntry() throws Exception {
        assertNull(map.put("anyKey", null));
        assertEquals(1, map.size());
        Object internal = getInternalVal(map);
        assertTrue(internal instanceof CompactMap.CompactMapEntry);
        Field valueField = internal.getClass().getDeclaredField("value");
        valueField.setAccessible(true);
        assertNull(valueField.get(internal));
    }

    @Test
    void caseInsensitiveKeyEquality_firstPutStoresDirectly() throws Exception {
        // Subclass with case‑insensitivity enabled
        CompactMap<String, Object> ciMap = new CompactMap<String, Object>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        assertNull(ciMap.put("ID", "first"));
        assertEquals(1, ciMap.size());
        // internal val should be the raw value because key matches single‑value key ignoring case
        Object internal = getInternalVal(ciMap);
        assertEquals("first", internal);
    }

    @Test
    void caseInsensitiveKeyEquality_secondPutOverwrites() throws Exception {
        CompactMap<String, Object> ciMap = new CompactMap<String, Object>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        ciMap.put("ID", "first");
        Object old = ciMap.put("Id", "second");
        assertEquals("first", old);
        assertEquals("second", ciMap.get("id"));
    }

    @Test
    void backingMapState_treeMapNullKeyThrowsNPE() throws Exception {
        TreeMap<String, Object> tree = new TreeMap<>();
        setInternalVal(map, tree);
        assertThrows(NullPointerException.class, () -> map.put(null, "someValue"));
    }

    @Test
    void backingMapState_treeMapIncompatibleKeyThrowsClassCast() throws Exception {
        TreeMap<String, Object> tree = new TreeMap<>();
        setInternalVal(map, tree);
        // Use a raw reference to bypass generic compile‑time checks
        @SuppressWarnings("rawtypes")
        CompactMap rawMap = (CompactMap) map;
        assertThrows(ClassCastException.class, () -> rawMap.put(12345, "numericKey"));
    }

    @Test
    void backingMapState_unmodifiableMapThrowsUnsupportedOperation() throws Exception {
        Map<String, Object> unmod = Collections.unmodifiableMap(new HashMap<>());
        setInternalVal(map, unmod);
        assertThrows(UnsupportedOperationException.class, () -> map.put("immutableKey", "immutableValue"));
    }

    @Test
    void compactArrayState_corruptedArrayLengthThrowsAIOOBE() throws Exception {
        // Length not a multiple of 2 (e.g., 3) simulates corruption
        setInternalVal(map, new Object[3]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.put("kCorrupt", "vCorrupt"));
    }

    @Test
    void singleEntryState_nullKeyOverwriteWhenCaseInsensitiveThrowsNPE() throws Exception {
        // Map configured case‑insensitive
        CompactMap<String, Object> ciMap = new CompactMap<String, Object>() {

            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }

            @Override
            protected String getSingleValueKey() {
                return "id";
            }

            @Override
            protected int compactSize() {
                return 3;
            }

            @Override
            protected Map<String, Object> getNewMap() {
                return new LinkedHashMap<>();
            }
        };
        // creates single entry with non‑null key
        ciMap.put("foo", "bar");
        assertThrows(NullPointerException.class, () -> ciMap.put(null, "newValue"));
    }

    @Override
    public V put(K key, V value) {
        if (key == null && isCaseInsensitive())
            throw new NullPointerException("null keys are not permitted when case‑insensitive");
        if (val == EMPTY_MAP)
            return handleEmptyPut(key, value);
        if (val instanceof CompactMapEntry)
            return handleSingleEntryPut((CompactMapEntry) val, key, value);
        if (val instanceof Object[])
            return handleCompactArrayPut((Object[]) val, key, value);
        @SuppressWarnings("unchecked")
        Map<K, V> map = (Map<K, V>) val;
        return map.put(key, value);
    }

//     @Override
//     public V get(Object key) {
//         if (key == null && isCaseInsensitive())
//             throw new NullPointerException("null keys are not permitted when case‑insensitive");
//         if (val == EMPTY_MAP)
//             return null;
//         if (val instanceof CompactMapEntry) {
//             CompactMapEntry e = (CompactMapEntry) val;
//             if (keysEqual(e.key, key))
//                 return e.value;
//             return null;
//         }
//         if (val instanceof Object[]) {
//             Object[] arr = (Object[]) val;
//             for (int i = 0; i < arr.length; i += 2) {
//                 if (keysEqual(arr[i], key))
//                     ???;
//                 return v;
//             }
//             return null;
//         }
//         @SuppressWarnings("unchecked")
//         Map<K, V> map = (Map<K, V>) val;
//         return map.get(key);
//     }

    @Override
    public int size() {
        if (val == EMPTY_MAP)
            return 0;
        if (val instanceof CompactMapEntry)
            return 1;
        if (val instanceof Object[])
            return ((Object[]) val).length / 2;
        @SuppressWarnings("unchecked")
        Map<K, V> map = (Map<K, V>) val;
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public void clear() {
        val = EMPTY_MAP;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<K> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<V> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Entry<K, V>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
    }
}