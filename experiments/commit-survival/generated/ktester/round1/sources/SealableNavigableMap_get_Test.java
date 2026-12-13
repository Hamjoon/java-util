package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_get_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    // Helper class used in the custom‑object test
    static class TestKey {

        private final int number;

        TestKey(int number) {
            this.number = number;
        }

        int getNumber() {
            return number;
        }

        // equals / hashCode are not used by TreeMap when a comparator is supplied,
        // but we implement them for completeness.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof TestKey))
                return false;
            return number == ((TestKey) o).number;
        }

        @Override
        public int hashCode() {
            return Objects.hash(number);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start unsealed for each test; individual tests can change the flag
        sealed = false;
        sealedSupplier = () -> sealed;
        // a concrete NavigableMap implementation that tolerates null keys/values
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        // verify null handling
        backingMap.put(null, null);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear references – helps GC and isolates tests
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    static Stream<Arguments> presentKeyProvider() {
        return Stream.of(Arguments.of("apple", "red"));
    }

    static Stream<Arguments> absentKeyProvider() {
        return Stream.of(Arguments.of("banana"));
    }

    @Test
    void get_returnsValueForExistingKey() {
        assertEquals(Integer.valueOf(1), sealableMap.get("one"));
        assertEquals(Integer.valueOf(2), sealableMap.get("two"));
        assertEquals(Integer.valueOf(3), sealableMap.get("three"));
    }

    @Test
    void get_returnsNullForMissingKey() {
        assertNull(sealableMap.get("nonexistent"));
    }

    @Test
    void get_returnsNullWhenKeyIsNull() {
        // The backing map was populated with a null key mapped to null
        assertNull(sealableMap.get(null));
    }

    @Test
    void get_behavesSameWhenSealed() {
        // Seal the map – get should still work because sealing only affects mutating operations
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed for this test");
        assertEquals(Integer.valueOf(1), sealableMap.get("one"));
        assertNull(sealableMap.get("missing"));
        assertNull(sealableMap.get(null));
    }

    // ---------- 1. Key present in map ----------
    @ParameterizedTest(name = "{index}: get({0}) → {1}")
    @MethodSource("presentKeyProvider")
    void get_keyPresentInMap(String key, String expectedValue) {
        // arrange a map that contains the required entry
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("apple", "red");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertEquals(expectedValue, sm.get(key));
    }

    // ---------- 2. Key absent from map ----------
    @ParameterizedTest(name = "{index}: get({0}) → null")
    @MethodSource("absentKeyProvider")
    void get_keyAbsentInMap(String key) {
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("apple", "red");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertNull(sm.get(key));
    }

    // ---------- 3. Empty map ----------
    @Test
    void get_anyKeyOnEmptyMap_returnsNull() {
        NavigableMap<String, String> empty = new TreeMap<>();
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(empty, () -> false);
        assertNull(sm.get("any"));
    }

    // ---------- 4. Null key not allowed ----------
    @Test
    void get_nullKeyOnTreeMap_throwsNullPointerException() {
        // TreeMap disallows null keys
        NavigableMap<String, String> treeMap = new TreeMap<>();
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(treeMap, () -> false);
        assertThrows(NullPointerException.class, () -> sm.get(null));
    }

    // ---------- 5. Incompatible key type ----------
    @Test
    void get_keyOfWrongType_throwsClassCastException() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("one", 1);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, () -> false);
        // Integer instead of String
        assertThrows(ClassCastException.class, () -> sm.get(123));
    }

    // ---------- 6. Key present with null value ----------
    @Test
    void get_keyPresentWithNullValue_returnsNull() {
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("keyWithNull", null);
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertNull(sm.get("keyWithNull"));
    }

    // ---------- 7. Key present after removal ----------
    @Test
    void get_keyRemoved_returnsNull() {
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("tempKey", "tempValue");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        // remove the entry and verify get returns null
        sm.remove("tempKey");
        assertNull(sm.get("tempKey"));
    }

    // ---------- 8. Case‑insensitive comparator ----------
    @Test
    void get_keyWithDifferentCase_usingCaseInsensitiveComparator_returnsValue() {
        NavigableMap<String, String> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.put("apple", "red");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertEquals("red", sm.get("Apple"));
    }

    // ---------- 9. Multiple entries – correct value returned ----------
    @Test
    void get_multipleEntries_returnsCorrectValue() {
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("apple", "red");
        map.put("banana", "yellow");
        map.put("cherry", "dark");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertEquals("dark", sm.get("cherry"));
    }

    // ---------- 10. Custom object key with comparator ----------
    @Test
    void get_customObjectKey_usingComparator_returnsValue() {
        // Comparator that orders TestKey by its numeric field
        Comparator<TestKey> comp = Comparator.comparingInt(TestKey::getNumber);
        NavigableMap<TestKey, String> map = new TreeMap<>(comp);
        map.put(new TestKey(5), "five");
        SealableNavigableMap<TestKey, String> sm = new SealableNavigableMap<>(map, () -> false);
        // A different instance but with the same numeric value should be considered equal by the comparator
        assertEquals("five", sm.get(new TestKey(5)));
    }

    // ---------- 11. Underlying map is null ----------
    @Test
    void get_underlyingMapIsNull_throwsNullPointerException() {
        // Construct the SealableNavigableMap with a null delegate
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, () -> sm.get("anyKey"));
    }
}
