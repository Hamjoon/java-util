package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CompactMap_put_Test {

    /**
     * The map under test – a concrete subclass with a tiny {@code compactSize}.
     */
    private CompactMap<String, String> map;

    /**
     * Create a fresh map before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>() {

//             @Override
//             protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

//             @Override
//             protected Map<String, Object> getNewMap(int size) {
                // size hint is ignored for the simple HashMap implementation
                return new HashMap<>(size);
            }

            @Override
            protected int compactSize() {
                // Use a very small compact size so we can trigger the transition
                // from the internal Object[] to a delegated Map quickly.
                return 2;
            }

            @Override
            protected String getSingleValueKey() {
                // Use a distinct key to test the “single value” optimisation.
                return "singleKey";
            }
        };
    }

    /**
     * Helper to read the private {@code val} field via reflection.
     */
    private Object internalVal(CompactMap<?, ?> map) throws Exception {
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(map);
    }

    @Test
    void putIntoEmptyMapReturnsNullAndStoresValue() {
        // given: an empty CompactMap (created in @BeforeEach)
        // when
        String previous = (String) map.put("a", "alpha");
        // then
        assertNull(previous, "put on an empty map should return null");
        assertEquals(1, map.size(), "size should be 1 after first insertion");
        assertEquals("alpha", map.get("a"), "value should be retrievable");
    }

    @Test
    void putOverwriteSingleEntryReturnsOldValue() {
        // given
        // triggers the single‑value optimisation
        map.put("singleKey", "first");
        assertEquals(1, map.size());
        assertEquals("first", map.get("singleKey"));
        // when
        String previous = (String) map.put("singleKey", "second");
        // then
        assertEquals("first", previous, "old value must be returned on overwrite");
        assertEquals(1, map.size(), "size stays 1 after overwrite");
        assertEquals("second", map.get("singleKey"));
    }

    @Test
    void putSecondEntryCreatesObjectArray() {
        // given: one entry already present (non‑optimised key)
        map.put("k1", "v1");
        assertEquals(1, map.size());
        // when: add a second distinct key
        Object previous = map.put("k2", "v2");
        // then
        assertNull(previous, "second insertion should return null");
        assertEquals(2, map.size(), "size should be 2 after second insertion");
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey("k2"));
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
        // internal representation is an Object[] – we cannot inspect it directly,
        // but the public behaviour (size, get, containsKey) confirms the transition.
    }

    @Test
    void putBeyondCompactSizeSwitchesToDelegatedMap() {
        // given: compactSize() == 2, we already have two entries
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertEquals(2, map.size());
        // when: add a third entry, which must cause a switch to a real Map
        Object previous = map.put("k3", "v3");
        // then
        assertNull(previous, "third insertion should return null");
        assertEquals(3, map.size(), "size should be 3 after third insertion");
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsKey("k2"));
        assertTrue(map.containsKey("k3"));
        assertEquals("v1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
        assertEquals("v3", map.get("k3"));
        // The internal `val` is now a Map; again we verify through the public API.
    }

    @Test
    void putWhenKeyAlreadyExistsInArrayOverwritesValue() {
        // given: two entries stored in the internal Object[]
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertEquals(2, map.size());
        // when: overwrite the value for an existing key
        String previous = (String) map.put("k1", "newV1");
        // then
        assertEquals("v1", previous, "old value must be returned");
        assertEquals(2, map.size(), "size stays unchanged after overwrite");
        assertEquals("newV1", map.get("k1"));
        assertEquals("v2", map.get("k2"));
    }

    /* ---- Empty map branch – key matches logical single key and value not collection ---- */
    @Test
    void emptyMapKeyMatchesLogicalSingleKeyAndValueNotCollection() throws Exception {
        // map is freshly created, val == EMPTY_MAP
        Object previous = map.put(null, "singleValue");
        assertNull(previous, "empty map put should return null");
        assertEquals(1, map.size());
        assertEquals("singleValue", map.get(null));
        // internal representation should be the raw value (String)
        Object internal = internalVal(map);
        assertTrue(internal instanceof String, "internal val should be the raw value");
        assertEquals("singleValue", internal);
    }

    /* ---- Empty map branch – fallback to CompactMapEntry ---- */
    @Test
    void emptyMapCreatesCompactMapEntryWhenKeyDoesNotMatchLogicalSingleKey() throws Exception {
        Object previous = map.put("kX", "vX");
        assertNull(previous);
        assertEquals(1, map.size());
        assertEquals("vX", map.get("kX"));
        Object internal = internalVal(map);
        assertEquals("CompactMapEntry", internal.getClass().getSimpleName(), "internal val should be a CompactMapEntry");
    }

    /* ---- Single entry overwrite – inner condition true (value not collection) ---- */
    @Test
    void singleEntryOverwriteRawValueWhenNewValueNotCollection() throws Exception {
        // create a single entry whose key matches getSingleValueKey()
        // raw value stored
        map.put("singleKey", "oldVA");
        assertEquals(1, map.size());
        Object previous = map.put("singleKey", "newVA");
        assertEquals("oldVA", previous);
        assertEquals(1, map.size());
        assertEquals("newVA", map.get("singleKey"));
        // internal val should now be the raw new value
        Object internal = internalVal(map);
        assertTrue(internal instanceof String);
        assertEquals("newVA", internal);
    }

    /* ---- Single entry overwrite – inner condition false (new value is a collection) ---- */
//     @Test
//     void singleEntryOverwriteCreatesCompactMapEntryWhenNewValueIsCollection() throws Exception {
//         // raw value
//         map.put("singleKey", "oldVB");
//         assertEquals(1, map.size());
//         Object[] newArray = new Object[] { "x" };
//         Object previous = map.put("singleKey", newArray);
//         assertEquals("oldVB", previous);
//         assertEquals(1, map.size());
//         assertArrayEquals(newArray, (Object[]) map.get("singleKey"));
//         Object internal = internalVal(map);
//         assertEquals("CompactMapEntry", internal.getClass().getSimpleName(), "internal val should be a CompactMapEntry after storing a collection");
//     }

    /* ---- Single entry add new key – conversion to array ---- */
    @Test
    void singleEntryAddNewKeyConvertsToObjectArray() throws Exception {
        // key does NOT match getSingleValueKey(), so a CompactMapEntry is used initially
        map.put("kC", "vC");
        assertEquals(1, map.size());
        Object previous = map.put("kC2", "vC2");
        assertNull(previous);
        assertEquals(2, map.size());
        assertEquals("vC", map.get("kC"));
        assertEquals("vC2", map.get("kC2"));
        Object internal = internalVal(map);
        assertTrue(internal instanceof Object[], "internal val should be an Object[] after conversion");
        Object[] arr = (Object[]) internal;
        // verify array layout (key,value,key,value)
        assertEquals("kC", arr[0]);
        assertEquals("vC", arr[1]);
        assertEquals("kC2", arr[2]);
        assertEquals("vC2", arr[3]);
    }

    /* ---- Empty map branch – key matches logical single key but value is a Map (collection) ---- */
//     @Test
//     void emptyMapKeyMatchesLogicalSingleKeyButValueIsMapCreatesEntry() throws Exception {
//         Map<String, String> inner = new HashMap<>();
//         inner.put("a", "b");
//         Object previous = map.put(null, inner);
//         assertNull(previous);
//         assertEquals(1, map.size());
//         assertEquals(inner, map.get(null));
//         Object internal = internalVal(map);
//         assertEquals("CompactMapEntry", internal.getClass().getSimpleName(), "When the value is a collection a CompactMapEntry must be used");
//     }

    /* ---- Array branch – overwrite existing null key ---- */
    @Test
    void arrayOverwriteExistingNullKey() throws Exception {
        map.put("a", "1");
        // now internal storage is an Object[]
        map.put(null, "vNull");
        assertEquals(2, map.size());
        Object previous = map.put(null, "newVNull");
        assertEquals("vNull", previous);
        assertEquals(2, map.size());
        assertEquals("newVNull", map.get(null));
        Object internal = internalVal(map);
        assertTrue(internal instanceof Object[], "still an Object[] after overwrite");
    }

    /* ---- Array branch – add new entry when size < compactSize (grow array) ---- */
    @Test
    void arrayAddNewEntryWhenSizeLessThanCompactSizeGrowsArray() throws Exception {
        // Use a map with a larger compactSize so that size 2 < compactSize
        CompactMap<String, Object> bigMap = new CompactMap<>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected Map<String, Object> getNewMap(int size) {
                return new HashMap<>(size);
            }

            @Override
            protected int compactSize() {
                return 5;
            }

            @Override
            protected String getSingleValueKey() {
                return "singleKey";
            }
        };
        bigMap.put("k1", "v1");
        bigMap.put("k2", "v2");
        assertEquals(2, bigMap.size());
        Object previous = bigMap.put("k3", "v3");
        assertNull(previous);
        assertEquals(3, bigMap.size());
        assertEquals("v3", bigMap.get("k3"));
        // internal storage must still be an Object[]
        Field f = CompactMap.class.getDeclaredField("val");
        f.setAccessible(true);
        Object internal = f.get(bigMap);
        assertTrue(internal instanceof Object[], "internal representation should still be an Object[]");
        assertEquals(6, ((Object[]) internal).length, "array should have grown to length 6");
    }

    /* ---- Array branch – add new entry with null value (grow array) ---- */
    @Test
    void arrayAddNewEntryWithNullValueGrowsArray() throws Exception {
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertEquals(2, map.size());
        Object previous = map.put("newKey", null);
        assertNull(previous);
        assertEquals(3, map.size());
        assertNull(map.get("newKey"));
        Object internal = internalVal(map);
        assertTrue(internal instanceof Object[], "still an Object[] after adding null value");
        // verify that the null value is stored at the correct position
        Object[] arr = (Object[]) internal;
        // find index of "newKey"
        int idx = -1;
        for (int i = 0; i < arr.length; i += 2) {
            if ("newKey".equals(arr[i])) {
                idx = i;
                break;
            }
        }
        assertTrue(idx >= 0, "newKey should be present in the internal array");
        assertNull(arr[idx + 1], "associated value should be null");
    }

    /* ---- Transition to Map when size == compactSize (default compactSize = 8) ---- */
    @Test
    void transitionToMapWhenSizeEqualsCompactSize() throws Exception {
        // Map with default compactSize (8)
        CompactMap<String, Object> defaultMap = new CompactMap<>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected Map<String, Object> getNewMap(int size) {
                return new HashMap<>(size);
            }

            // Do NOT override compactSize – use the library default (8)
            @Override
            protected String getSingleValueKey() {
                return "singleKey";
            }
        };
        // Fill exactly compactSize entries (8)
        for (int i = 1; i <= 8; i++) {
            defaultMap.put("k" + i, "v" + i);
        }
        assertEquals(8, defaultMap.size());
        // Adding the ninth entry should trigger the switch to a delegated Map
        Object previous = defaultMap.put("k9", "v9");
        assertNull(previous);
        assertEquals(9, defaultMap.size());
        assertEquals("v9", defaultMap.get("k9"));
        Object internal = internalVal(defaultMap);
        assertTrue(internal instanceof Map, "internal val should now be a Map after transition");
    }

    /* ---- Map branch – delegate to underlying Map (overwrite) ---- */
    @Test
    void mapBranchDelegateOverwriteReturnsPreviousValue() throws Exception {
        // Prepare a map that has already transitioned to a Map
        CompactMap<String, Object> transitioned = new CompactMap<>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected Map<String, Object> getNewMap(int size) {
                return new HashMap<>(size);
            }

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected String getSingleValueKey() {
                return "singleKey";
            }
        };
        // Fill three entries → transition occurs after the third put
        transitioned.put("k1", "v1");
        transitioned.put("k2", "v2");
        // now internal is a Map
        transitioned.put("k3", "v3");
        assertTrue(internalVal(transitioned) instanceof Map);
        // Overwrite an existing key
        Object previous = transitioned.put("k2", "newV2");
        assertEquals("v2", previous);
        assertEquals("newV2", transitioned.get("k2"));
        assertEquals(3, transitioned.size());
    }

    /* ---- Map branch – add new key after transition to Map ---- */
    @Test
    void mapBranchAddNewKeyAfterTransition() throws Exception {
        // Use the same map from the previous test (already a Map)
        CompactMap<String, Object> transitioned = new CompactMap<>() {

            @Override
            protected Map<String, Object> getNewMap() {
                return new HashMap<>();
            }

            @Override
            protected Map<String, Object> getNewMap(int size) {
                return new HashMap<>(size);
            }

            @Override
            protected int compactSize() {
                return 2;
            }

            @Override
            protected String getSingleValueKey() {
                return "singleKey";
            }
        };
        // Trigger transition
        transitioned.put("k1", "v1");
        transitioned.put("k2", "v2");
        transitioned.put("k3", "v3");
        assertTrue(internalVal(transitioned) instanceof Map);
        // Add a brand‑new key
        Object previous = transitioned.put("k10", "v10");
        assertNull(previous);
        assertEquals("v10", transitioned.get("k10"));
        assertEquals(4, transitioned.size());
    }

    /* ---- Single entry overwrite existing CompactMapEntry, new value is a collection ---- */
//     @Test
//     void singleEntryOverwriteCompactMapEntryWithCollectionValue() throws Exception {
//         // First put a key that does NOT match getSingleValueKey() → CompactMapEntry is used
//         map.put("kX", "vX");
//         assertEquals(1, map.size());
//         Object[] newArray = new Object[] { "y" };
//         Object previous = map.put("kX", newArray);
//         assertEquals("vX", previous);
//         assertEquals(1, map.size());
//         assertArrayEquals(newArray, (Object[]) map.get("kX"));
//         Object internal = internalVal(map);
//         assertEquals("CompactMapEntry", internal.getClass().getSimpleName(), "after overwriting with a collection the internal representation stays a CompactMapEntry");
//     }
}