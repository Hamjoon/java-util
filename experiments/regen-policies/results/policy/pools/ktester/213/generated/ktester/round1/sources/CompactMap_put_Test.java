package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CompactMap_put_Test {

    /**
     * A map with a very small compact size so we can trigger state changes quickly.
     */
    private CompactMap<String, Object> map;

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

    /**
     * Empty → single entry using the single‑value‑key optimisation.
     */
    @Test
    void putIntoEmptyMap_optimisedSingleValueKey() {
        assertTrue(map.isEmpty());
        // first put returns null
        assertNull(map.put("id", 42));
        assertEquals(1, map.size());
        assertEquals(42, map.get("id"));
    }

    /**
     * Empty → single entry when the optimisation does NOT apply.
     */
    @Test
    void putIntoEmptyMap_createsEntry() {
        assertTrue(map.isEmpty());
        assertNull(map.put("name", "Alice"));
        assertEquals(1, map.size());
        assertEquals("Alice", map.get("name"));
    }

    /**
     * Single entry state – overwrite the existing key.
     */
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

    /**
     * Single entry → compact array when a second distinct key is added.
     */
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

    /**
     * Compact array → backing map when the number CompactMap_put_Testentries exceeds {@code compactSize()}.
     */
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

    /**
     * Putting a {@link java.util.Map} as a value must NOT trigger the single‑value optimisation.
     */
    @Test
    void putMapValueDoesNotUseSingleValueOptimisation() {
        Map<String, Integer> inner = Map.of("a", 1);
        // key matches singleValueKey but value is a Map
        assertNull(map.put("id", inner));
        assertEquals(1, map.size());
        assertSame(inner, map.get("id"));
    }

    /**
     * Putting an {@code Object[]} as a value must also bypass the optimisation.
     */
    @Test
    void putArrayValueDoesNotUseSingleValueOptimisation() {
        Object[] array = new Object[] { "x", "y" };
        assertNull(map.put("id", array));
        assertEquals(1, map.size());
        assertSame(array, map.get("id"));
    }

    /**
     * EmptyMapState – Direct Single‑Value Storage (key equals single‑value key).
     */
    @Test
    void emptyMapState_directSingleValueStorage() throws Exception {
        assertTrue(map.isEmpty());
        assertNull(map.put("id", "singleValue"));
        assertEquals(1, map.size());
        // internal `val` should now be the raw value, not a CompactMapEntry nor a Map
        Object internal = getInternalVal(map);
        assertEquals("singleValue", internal);
    }

    /**
     * EmptyMapState – Create CompactMapEntry when key does not match single‑value key.
     */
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

    /**
     * BackingMapState – put into an existing backing map (new key).
     */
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

    /**
     * BackingMapState – put overwriting an existing key returns previous value.
     */
    @Test
    void backingMapState_putOverwriteReturnsOldValue() throws Exception {
        Map<String, Object> backing = new LinkedHashMap<>();
        backing.put("a", 1);
        setInternalVal(map, backing);
        Object old = map.put("a", 10);
        assertEquals(1, old);
        assertEquals(10, backing.get("a"));
    }

    /**
     * CompactArrayState – first insertion when internal storage is an Object[].
     */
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

    /**
     * CompactArrayState – overwrite an existing key returns the old value.
     */
    @Test
    void compactArrayState_overwriteExistingKey() throws Exception {
        // Initialise compact array with one entry
        setInternalVal(map, new Object[] { "k1", "v1" });
        Object old = map.put("k1", "v2");
        assertEquals("v1", old);
        assertEquals("v2", map.get("k1"));
    }

    /**
     * SingleEntryState – transition to compact array when a second distinct key is added.
     */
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

    /**
     * EmptyMapState – single‑value key with a Map value falls back to CompactMapEntry.
     */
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

    /**
     * EmptyMapState – single‑value key with an Object[] value falls back to CompactMapEntry.
     */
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

    /**
     * SingleEntryState – overwrite existing key returns previous value.
     */
    @Test
    void singleEntryState_overwriteExistingKey() throws Exception {
        // creates CompactMapEntry
        map.put("foo", "bar");
        Object old = map.put("foo", "newBar");
        assertEquals("bar", old);
        assertEquals("newBar", map.get("foo"));
    }

    /**
     * SingleEntryState – overwrite with null value returns previous non‑null value.
     */
    @Test
    void singleEntryState_overwriteWithNullValue() throws Exception {
        map.put("foo", "newBar");
        Object old = map.put("foo", null);
        assertEquals("newBar", old);
        assertNull(map.get("foo"));
    }

    /**
     * CompactArrayState – transition to backing map when exceeding compact size.
     */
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

    /**
     * EmptyMapState – handling of a null key (creates CompactMapEntry).
     */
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

    /**
     * EmptyMapState – storing a null value (creates CompactMapEntry).
     */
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

    /**
     * CaseInsensitiveKeyEquality – first put with different casing stores directly.
     */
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

    /**
     * CaseInsensitiveKeyEquality – second put with another case variant overwrites and returns old value.
     */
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

    /**
     * BackingMapState – TreeMap does not allow null keys (should throw NPE).
     */
    @Test
    void backingMapState_treeMapNullKeyThrowsNPE() throws Exception {
        TreeMap<String, Object> tree = new TreeMap<>();
        setInternalVal(map, tree);
        assertThrows(NullPointerException.class, () -> map.put(null, "someValue"));
    }

    /**
     * BackingMapState – TreeMap with incompatible key type throws ClassCastException.
     */
    @Test
    void backingMapState_treeMapIncompatibleKeyThrowsClassCast() throws Exception {
        TreeMap<String, Object> tree = new TreeMap<>();
        setInternalVal(map, tree);
        // Use a raw reference to bypass generic compile‑time checks
        @SuppressWarnings("rawtypes")
        CompactMap rawMap = (CompactMap) map;
        assertThrows(ClassCastException.class, () -> rawMap.put(12345, "numericKey"));
    }

    /**
     * BackingMapState – unmodifiable map throws UnsupportedOperationException on put.
     */
    @Test
    void backingMapState_unmodifiableMapThrowsUnsupportedOperation() throws Exception {
        Map<String, Object> unmod = Collections.unmodifiableMap(new HashMap<>());
        setInternalVal(map, unmod);
        assertThrows(UnsupportedOperationException.class, () -> map.put("immutableKey", "immutableValue"));
    }

    /**
     * CompactArrayState – corrupted array length should cause ArrayIndexOutOfBoundsException.
     */
    @Test
    void compactArrayState_corruptedArrayLengthThrowsAIOOBE() throws Exception {
        // Length not a multiple of 2 (e.g., 3) simulates corruption
        setInternalVal(map, new Object[3]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> map.put("kCorrupt", "vCorrupt"));
    }

    /**
     * SingleEntryState – null key overwrite when case‑insensitive should throw NPE.
     */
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
}
