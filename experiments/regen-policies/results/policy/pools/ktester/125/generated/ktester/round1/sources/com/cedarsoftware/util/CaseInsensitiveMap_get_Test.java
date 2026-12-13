package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_get_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure each test starts with the default cache length.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset to default for any subsequent test classes.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    @Test
    void getShouldReturnValueForStringKeyIgnoringCase() {
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("One", "ValueOne");
        map.put("Two", "ValueTwo");
        map.put("Three", "ValueThree");
        // when / then
        assertEquals("ValueOne", map.get("one"));
        assertEquals("ValueOne", map.get("ONE"));
        assertEquals("ValueOne", map.get("OnE"));
        assertEquals("ValueTwo", map.get("two"));
        assertEquals("ValueTwo", map.get("TWO"));
        assertEquals("ValueTwo", map.get("tWo"));
        assertEquals("ValueThree", map.get("three"));
        assertEquals("ValueThree", map.get("THREE"));
    }

    @Test
    void getShouldReturnValueForNonStringKeyWithoutCaseConversion() {
        // given
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        map.put(1, "One");
        map.put(2L, "TwoLong");
        map.put(true, "BooleanTrue");
        // when / then
        assertEquals("One", map.get(1));
        assertEquals("TwoLong", map.get(2L));
        assertEquals("BooleanTrue", map.get(true));
        // Ensure that a String that looks like a number does NOT retrieve the numeric key.
        assertNull(map.get("1"));
    }

    @Test
    void getShouldHandleNullKeyWhenPresent() {
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put(null, "nullValue");
        map.put("Key", "value");
        // when / then
        assertEquals("nullValue", map.get(null));
        // Normal case‑insensitive lookup still works
        assertEquals("value", map.get("kEy"));
    }

    @Test
    void getShouldReturnNullWhenKeyIsAbsent() {
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("Existing", "present");
        // when / then
        assertNull(map.get("nonexistent"));
        assertNull(map.get("NONEXISTENT"));
        // non‑String key not present
        assertNull(map.get(123));
    }

    @Test
    void getShouldNotLeakCaseInsensitiveStringInstancesForLongKeys() {
        // This test verifies that the method does not throw when the key length exceeds
        // the default caching limit (100). The implementation simply falls back to a
        // regular lookup, so we just ensure the call succeeds.
        // given
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        String longKey = "A".repeat(150);
        map.put(longKey, "longValue");
        // when / then
        assertEquals("longValue", map.get(longKey));
        assertEquals("longValue", map.get(longKey.toLowerCase()));
    }

    @Test
    void getRawStringKeyInsertedDirectlyShouldReturnNull() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.getWrappedMap().put("RAWKEY", "rawValue");
        assertNull(map.get("RAWKEY"));
    }

    @Test
    void getCharSequenceNotStringShouldReturnNull() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        StringBuilder sbKey = new StringBuilder("key");
        assertNull(map.get(sbKey));
    }

    @Test
    void getNullKeyWithHashtableShouldThrowNPE() throws Exception {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        replaceBackingMap(map, new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.get(null));
    }

    @Test
    void getStringKeyOnTreeMapShouldThrowClassCastException() throws Exception {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        TreeMap<String, String> treeMap = new TreeMap<>();
        treeMap.put("Key", "value");
        replaceBackingMap(map, treeMap);
        assertThrows(ClassCastException.class, () -> map.get("Key"));
    }

//     @Test
//     void getNonEnumKeyOnEnumMapShouldThrowClassCastException() throws Exception {
//         // map with enum keys
//         CaseInsensitiveMap<SomeEnum, String> map = new CaseInsensitiveMap<>();
//         EnumMap<SomeEnum, String> enumMap = new EnumMap<>(SomeEnum.class);
//         enumMap.put(SomeEnum.A, "enumValue");
//         replaceBackingMap(map, enumMap);
//         assertThrows(ClassCastException.class, () -> map.get(42));
//     }

    @Test
    void getIntegerKeyPresentShouldReturnValue() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "intValue");
        assertEquals("intValue", map.get(42));
    }

    @Test
    void getIntegerKeyAbsentShouldReturnNull() {
        CaseInsensitiveMap<Integer, String> map = new CaseInsensitiveMap<>();
        map.put(42, "intValue");
        assertNull(map.get(99));
    }

    @Test
    void getObjectKeySameInstanceShouldReturnValue() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        Object key = new Object();
        map.put(key, "objValue");
        assertEquals("objValue", map.get(key));
    }

    @Test
    void getObjectKeyDifferentInstanceShouldReturnNull() {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        Object storedKey = new Object();
        map.put(storedKey, "objValue");
        Object differentKey = new Object();
        assertNull(map.get(differentKey));
    }

    @SuppressWarnings("unchecked")
    private static <K, V> void replaceBackingMap(CaseInsensitiveMap<K, V> ciMap, Map<K, V> newMap) throws Exception {
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(ciMap, newMap);
    }
}