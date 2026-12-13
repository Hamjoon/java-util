package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_get_Test {

    /**
     * The map under test.
     */
    private SealableMap<String, Integer> map;

    /**
     * Backing flag used by the {@link #sealedSupplier} to indicate the sealed state.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that returns the current {@link #sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Common test data used by several test methods.
     */
    private static final String KEY_ONE = "one";

    private static final String KEY_TWO = "two";

    private static final String KEY_THREE = "three";

    /**
     * Simple custom key class whose equality is based on an internal id.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && Objects.equals(id, ((CustomKey) o).id);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(id);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh SealableMap for every test and populate it with
        // deterministic data, mirroring the original test class.
        map = new SealableMap<>(sealedSupplier);
        map.put(KEY_ONE, 1);
        map.put(KEY_TWO, 2);
        map.put(KEY_THREE, 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required – the map will be garbage‑collected.
        map = null;
    }

    @Test
    void get_returnsValueForExistingKey() {
        assertEquals(1, map.get(KEY_ONE), "Should return the value associated with the key");
        assertEquals(2, map.get(KEY_TWO), "Should return the value associated with the key");
        assertEquals(3, map.get(KEY_THREE), "Should return the value associated with the key");
    }

    @Test
    void get_returnsNullWhenKeyIsAbsent() {
        assertNull(map.get("non‑existent"), "Missing key must yield null");
    }

    @Test
    void get_returnsNullWhenKeyAndValueAreNull() {
        // The map was pre‑populated with a null key mapping to a null value.
        assertNull(map.get(null), "Null key that maps to null must return null");
    }

    @Test
    void get_returnsNullWhenKeyIsNullAndNoMappingExists() {
        // Remove the existing null→null entry first.
        map.remove(null);
        assertNull(map.get(null), "Null key with no mapping must return null");
    }

    @Test
    void get_isAllowedWhenMapIsSealed() {
        // switch to sealed mode
        sealedState = true;
        // Getting a value must still work and must not throw.
        assertEquals(1, map.get(KEY_ONE), "Get should succeed even when sealed");
        assertEquals(2, map.get(KEY_TWO), "Get should succeed even when sealed");
        assertEquals(3, map.get(KEY_THREE), "Get should succeed even when sealed");
    }

    @Test
    void get_returnsNullForMissingKeyWhenSealed() {
        sealedState = true;
        assertNull(map.get("missing"), "Missing key must still return null when sealed");
    }

    @Test
    void get_doesNotAlterMapStateWhenSealed() {
        sealedState = true;
        int sizeBefore = map.size();
        // invoke get – should be a read‑only operation
        map.get(KEY_ONE);
        assertEquals(sizeBefore, map.size(), "Map size must remain unchanged after get");
    }

    @Test
    void get_doesNotAcceptIncompatibleKeyTypes() {
        // The map is typed <String,Integer>. Supplying a key of a different type
        // should simply return null (as per Map contract) rather than throwing.
        assertNull(map.get(12345), "Incompatible key type should yield null");
    }

    @Test
    void get_retrievesValueFromStringMap() {
        SealableMap<String, String> stringMap = new SealableMap<>(sealedSupplier);
        stringMap.put("existingKey", "value1");
        assertEquals("value1", stringMap.get("existingKey"));
    }

    @Test
    void get_returnsNullForMissingKeyInStringMap() {
        SealableMap<String, String> stringMap = new SealableMap<>(sealedSupplier);
        assertNull(stringMap.get("missingKey"));
    }

    @Test
    void get_nullKeyWithExplicitNonNullValue() {
        SealableMap<String, String> stringMap = new SealableMap<>(sealedSupplier);
        stringMap.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", stringMap.get(null));
    }

    @Test
    void get_nullKeyWhenNoMappingExists() {
        SealableMap<String, String> stringMap = new SealableMap<>(sealedSupplier);
        // No entry for null
        assertNull(stringMap.get(null));
    }

    @Test
    void get_nullKeyWhenMapIsEmpty() {
        SealableMap<String, String> emptyMap = new SealableMap<>(sealedSupplier);
        assertNull(emptyMap.get("anyKey"));
    }

    @Test
    void get_keyMappedToNullValueReturnsNull() {
        SealableMap<String, String> mapWithNullVal = new SealableMap<>(sealedSupplier);
        mapWithNullVal.put("keyWithNullValue", null);
        assertNull(mapWithNullVal.get("keyWithNullValue"));
    }

    @Test
    void get_afterPutNewEntryReturnsNewValue() {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("newKey", "newValue");
        assertEquals("newValue", map.get("newKey"));
    }

    @Test
    void get_afterRemoveExistingEntryReturnsNull() {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("existingKey", "value1");
        map.remove("existingKey");
        assertNull(map.get("existingKey"));
    }

    @Test
    void get_afterClearReturnsNull() {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("newKey", "newValue");
        map.clear();
        assertNull(map.get("newKey"));
    }

    @Test
    void get_equalButDifferentStringInstance() {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("existingKey", "value1");
        assertEquals("value1", map.get(new String("existingKey")));
    }

    @Test
    void get_incompatibleKeyTypeReturnsNull() {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("existingKey", "value1");
        assertNull(map.get(42));
    }

    @Test
    void get_returnsSameMutableListInstance() {
        SealableMap<String, List<String>> map = new SealableMap<>(sealedSupplier);
        List<String> mutableList = new ArrayList<>();
        mutableList.add("a");
        map.put("mutableKey", mutableList);
        List<String> retrieved = map.get("mutableKey");
        assertSame(mutableList, retrieved, "Should return the exact same List instance");
    }

    @Test
    void get_customKeyEqualityWorks() {
        SealableMap<CustomKey, String> map = new SealableMap<>(sealedSupplier);
        map.put(new CustomKey("id123"), "customValue");
        assertEquals("customValue", map.get(new CustomKey("id123")));
    }

    @Test
    void get_throwsNullPointerExceptionWhenBackingMapIsNull() throws Exception {
        // Create a SealableMap normally, then inject a null backing map via reflection.
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // force the internal map to be null
        mapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.get("anyKey"), "Calling get on a SealableMap with a null backing map must throw NPE");
    }

    @Test
    void get_throwsClassCastExceptionForIncompatibleKeyInTreeMap() throws Exception {
        // TreeMap<String,String> will throw ClassCastException when a non‑String key is used.
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("a", "alpha");
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        // Inject the TreeMap as the backing map.
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, treeMap);
        assertThrows(ClassCastException.class, () -> map.get(42), "TreeMap should throw ClassCastException for an Integer key");
    }

    @Test
    void get_propagatesExceptionFromComparator() throws Exception {
        // Comparator that throws IllegalArgumentException when key equals "badKey".
        Comparator<String> badComparator = (a, b) -> {
            if ("badKey".equals(a) || "badKey".equals(b)) {
                throw new IllegalArgumentException("bad key!");
            }
            return a.compareTo(b);
        };
        TreeMap<String, String> treeMap = new TreeMap<>(badComparator);
        treeMap.put("goodKey", "good");
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        // Inject the custom TreeMap.
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, treeMap);
        assertThrows(IllegalArgumentException.class, () -> map.get("badKey"), "Exception from comparator must propagate through get()");
    }

    @ParameterizedTest(name = "[{index}] key=\"{0}\" → expected=\"{1}\"")
    @CsvSource({ "existingKey, value1", "missingKey, ''" })
    void get_parameterizedStringMap(String key, String expected) {
        SealableMap<String, String> map = new SealableMap<>(sealedSupplier);
        map.put("existingKey", "value1");
        assertEquals(expected.isEmpty() ? null : expected, map.get(key));
    }
}
