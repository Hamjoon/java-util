import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.Hashtable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class CaseInsensitiveMap_put_Test {

//     private CaseInsensitiveMap<Object, String> map;

    class RecordingMap extends AbstractMap<Object, String> {

        private final Map<Object, String> delegate = new LinkedHashMap<>();

        private Object lastKey;

        @Override
        public String put(Object key, String value) {
            lastKey = key;
            return delegate.put(key, value);
        }

        Object getLastKey() {
            return lastKey;
        }

        @Override
        public Set<Entry<Object, String>> entrySet() {
            return delegate.entrySet();
        }
    }

    // -----------------------------------------------------------------
//     class RecordingMap extends AbstractMap<Object, String> {

        private final Map<Object, String> delegate = new LinkedHashMap<>();

        private Object lastKey;

        @Override
        public String put(Object key, String value) {
            lastKey = key;
            return delegate.put(key, value);
        }

        Object getLastKey() {
            return lastKey;
        }

        @Override
        public Set<Entry<Object, String>> entrySet() {
            return delegate.entrySet();
        }
    }

//     class RecordingMap extends AbstractMap<Object, String> {

        private final Map<Object, String> delegate = new LinkedHashMap<>();

        private Object lastKey;

        @Override
        public String put(Object key, String value) {
            lastKey = key;
            return delegate.put(key, value);
        }

        Object getLastKey() {
            return lastKey;
        }

        @Override
        public Set<Entry<Object, String>> entrySet() {
            return delegate.entrySet();
        }
    }

    // Helper map that records the exact key instance received.
    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal LinkedHashMap
//         map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC and ensure isolation between tests
        map.clear();
    }

    /**
     * Returns the internal {@code CaseInsensitiveString} class (an inner class of
     * {@code CaseInsensitiveMap}). Used to verify that keys are wrapped.
     */
//     private Class<?> getCaseInsensitiveStringClass() {
//         for (Class<?> c : CaseInsensitiveMap.class.getDeclaredClasses()) {
//             if (c.getSimpleName().equals("CaseInsensitiveString")) {
//                 return c;
//             }
//         }
//         throw new IllegalStateException("CaseInsensitiveString class not found");
//     }

    // ---------- String key handling (case‑insensitive storage) ----------
    private static Stream<Arguments> stringKeyCases() {
        return Stream.of(Arguments.of("TestKey", "firstValue", null, "Insert a new entry with a String key."), Arguments.of("testkey", "secondValue", "firstValue", "Insert another entry with a String key that differs only in case."), Arguments.of("TESTKEY", null, "secondValue", "Replace the value again using a different case and a null value."));
    }

    // ---------- Non‑String key handling ----------
    private static Stream<Arguments> nonStringKeyCases() {
        return Stream.of(Arguments.of(123, "numericValue", null, "Insert an entry whose key is not a String (Integer)."), Arguments.of(123, "newNumericValue", "numericValue", "Insert another entry with the same non‑String key."), Arguments.of(true, "booleanValue", null, "Insert an entry with a Boolean key."));
    }

    // ---------- Null key handling ----------
    private static Stream<Arguments> nullKeyCases() {
        return Stream.of(Arguments.of("nullKeyValue", null, "Insert an entry with a null key."), Arguments.of("updatedNullKeyValue", "nullKeyValue", "Insert another entry with a null key."));
    }

    // ---------- Empty string key handling ----------
    private static Stream<Arguments> emptyStringKeyCases() {
        return Stream.of(Arguments.of("", "emptyFirst", null, "Insert an entry whose key is an empty String."), Arguments.of("", "emptySecond", "emptyFirst", "Insert again with the same empty String."));
    }

    // ---------- ConcurrentSkipListMap (Comparable requirement) ----------
    private static Stream<Arguments> concurrentSkipListCases() {
        return Stream.of(Arguments.of("ConcurrentKey", "cValue1", null, "First insertion into ConcurrentSkipListMap."), Arguments.of("concurrentkey", "cValue2", "cValue1", "Replace with different case."));
    }

    // ---------- CharSequence (non‑String) key handling ----------
    private static Stream<Arguments> charSequenceKeyCases() {
        StringBuilder sb = new StringBuilder("builderKey");
        return Stream.of(Arguments.of(sb, "builderValue1", null, "First insertion with StringBuilder."), Arguments.of(sb, "builderValue2", "builderValue1", "Second insertion with same StringBuilder instance."));
    }

    // ---------- Null value for non‑String key ----------
    private static Stream<Arguments> nullValueNonStringCases() {
        return Stream.of(Arguments.of(456, "numericFirst", null, "First insertion with non‑null value."), Arguments.of(456, null, "numericFirst", "Replace with null value."));
    }

    @Test
    void put_StringKey_IsCaseInsensitive() {
        // given
        String firstKey = "Key";
        // same letters, different case
        String secondKey = "key";
        String firstValue = "value1";
        String secondValue = "value2";
        // when
        String returnedFirst = map.put(firstKey, firstValue);
        String returnedSecond = map.put(secondKey, secondValue);
        // then
        assertNull(returnedFirst, "First insertion should return null");
        assertEquals(firstValue, returnedSecond, "Second insertion should return the previous value");
        assertEquals(1, map.size(), "Map size should be 1 after case‑insensitive replacement");
        assertEquals(secondValue, map.get("KEY"));
        assertEquals(secondValue, map.get("key"));
        assertEquals(secondValue, map.get(firstKey));
        assertTrue(map.keySet().contains(firstKey), "Key set should contain the original key string");
        assertFalse(map.keySet().contains(secondKey), "Key set should not contain a duplicate case‑variant key");
    }

    @Test
    void put_NonStringKey_BehavesLikeRegularMap() {
        // given
        Integer key = 42;
        String firstValue = "answer";
        String secondValue = "the answer";
        // when
        String returnedFirst = map.put(key, firstValue);
        String returnedSecond = map.put(key, secondValue);
        // then
        assertNull(returnedFirst, "First insertion with non‑String key should return null");
        assertEquals(firstValue, returnedSecond, "Second insertion should return the previous value");
        assertEquals(1, map.size(), "Map size should remain 1 for the same non‑String key");
        assertEquals(secondValue, map.get(key), "Value should be updated to the second value");
    }

    @Test
    void put_NullKey_AllowsNullKey() {
        // given
        String value = "nullKeyValue";
        // when
        String returned = map.put(null, value);
        // then
        assertNull(returned, "Putting a null key for the first time should return null");
        assertEquals(1, map.size(), "Map should contain exactly one entry after inserting null key");
        assertEquals(value, map.get(null), "Retrieving with null key should return the stored value");
        assertTrue(map.containsKey(null), "Map should report that it contains the null key");
    }

    /**
     * Replaces the private {@code map} field of a {@link CaseInsensitiveMap}
     * with the supplied delegate. This allows us to test behaviour with
     * different underlying map implementations.
     */
//     @SuppressWarnings("unchecked")
//     private <K, V> CaseInsensitiveMap<K, V> withDelegateMap(Map<K, V> delegate) {
//         try {
//             CaseInsensitiveMap<K, V> cim = new CaseInsensitiveMap<>();
//             Field f = CaseInsensitiveMap.class.getDeclaredField("map");
//             f.setAccessible(true);
//             f.set(cim, delegate);
//             return cim;
//         } catch (ReflectiveOperationException e) {
//             throw new RuntimeException(e);
//         }
//     }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("stringKeyCases")
    void put_StringKeyHandling(String key, String value, String expectedPrev, String description) {
        String prev = map.put(key, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nonStringKeyCases")
    void put_NonStringKeyHandling(Object key, String value, String expectedPrev, String description) {
        String prev = map.put(key, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullKeyCases")
    void put_NullKeyHandling(String value, String expectedPrev, String description) {
        String prev = map.put(null, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    // ---------- String key transformation verification ----------
//     @Test
//     void put_StringKey_TransformsToCaseInsensitiveString() throws Exception {
//         // A simple delegate map that records the exact key instance received.
//         class RecordingMap extends AbstractMap<Object, String> {
// 
//             private final Map<Object, String> delegate = new LinkedHashMap<>();
// 
//             private Object lastKey;
// 
//             @Override
//             public String put(Object key, String value) {
//                 lastKey = key;
//                 return delegate.put(key, value);
//             }
// 
//             Object getLastKey() {
//                 return lastKey;
//             }
// 
//             @Override
//             public Set<Entry<Object, String>> entrySet() {
//                 return delegate.entrySet();
//             }
//         }
//         RecordingMap recordingMap = new RecordingMap();
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(recordingMap);
//         // first insertion – key should be wrapped
//         String firstValue = "value1";
//         String firstKey = "MixedCase";
//         assertNull(cim.put(firstKey, firstValue));
//         // verify that the key stored in the delegate is a CaseInsensitiveString
//         Class<?> ciStringClass = getCaseInsensitiveStringClass();
//         assertTrue(ciStringClass.isInstance(recordingMap.getLastKey()), "Delegate map should receive a CaseInsensitiveString instance");
//         // second insertion with different case – should replace and return previous value
//         String secondValue = "value2";
//         String secondKey = "MIXEDcase";
//         assertEquals(firstValue, cim.put(secondKey, secondValue));
//         // The delegate should still hold a CaseInsensitiveString (same instance type)
//         assertTrue(ciStringClass.isInstance(recordingMap.getLastKey()), "Delegate map should still receive a CaseInsensitiveString on replacement");
//     }

    // ---------- Non‑String key that is already a CaseInsensitiveString ----------
//     @Test
//     void put_AlreadyCaseInsensitiveString_IsTreatedAsNonString() throws Exception {
//         Class<?> ciStringClass = getCaseInsensitiveStringClass();
//         // create an instance via reflection: new CaseInsensitiveString("alreadyCI")
//         Object ciKey = ciStringClass.getConstructor(String.class).newInstance("alreadyCI");
//         // Use a normal map as delegate
//         Map<Object, String> delegate = new LinkedHashMap<>();
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(delegate);
//         // first put – should be stored as the raw ciKey (no extra wrapping)
//         assertNull(cim.put(ciKey, "ciValue"));
//         assertSame(ciKey, delegate.keySet().iterator().next(), "The raw CaseInsensitiveString instance should be used as the key");
//         // second put with the same instance – should replace and return previous value
//         assertEquals("ciValue", cim.put(ciKey, "newCiValue"));
//     }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("emptyStringKeyCases")
    void put_EmptyStringKey(String key, String value, String expectedPrev, String description) {
        String prev = map.put(key, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    // ---------- Underlying map rejects null key (TreeMap) ----------
//     @Test
//     void put_NullKey_OnTreeMap_PropagatesNullPointerException() {
//         // TreeMap with natural ordering does not allow null keys
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(new TreeMap<>());
//         assertThrows(NullPointerException.class, () -> cim.put(null, "someValue"), "TreeMap should throw NPE for null key and it must propagate");
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("concurrentSkipListCases")
//     void put_ConcurrentSkipListMap(String key, String value, String expectedPrev, String description) {
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(new ConcurrentSkipListMap<>());
//         String prev = cim.put(key, value);
//         if (expectedPrev == null) {
//             assertNull(prev, description);
//         } else {
//             assertEquals(expectedPrev, prev, description);
//         }
//     }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("charSequenceKeyCases")
    void put_CharSequenceKey(Object key, String value, String expectedPrev, String description) {
        String prev = map.put(key, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullValueNonStringCases")
    void put_NullValue_NonStringKey(Object key, String value, String expectedPrev, String description) {
        String prev = map.put(key, value);
        if (expectedPrev == null) {
            assertNull(prev, description);
        } else {
            assertEquals(expectedPrev, prev, description);
        }
    }

    // ---------- ConcurrentHashMap null value handling ----------
//     @Test
//     void put_NullValue_OnConcurrentHashMap_ThrowsNullPointerException() {
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> cim.put("anyStringKey", null), "ConcurrentHashMap does not allow null values; exception must propagate");
//     }

    // ---------- Hashtable null value handling ----------
//     @Test
//     void put_NullValue_OnHashtable_ThrowsNullPointerException() {
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(new Hashtable<>());
//         assertThrows(NullPointerException.class, () -> cim.put(123, null), "Hashtable does not allow null values; exception must propagate");
//     }

    // ---------- Unmodifiable map exception propagation ----------
//     @Test
//     void put_OnUnmodifiableMap_ThrowsUnsupportedOperationException() {
//         Map<Object, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(unmodifiable);
//         assertThrows(UnsupportedOperationException.class, () -> cim.put("immutableKey", "someValue"), "Unmodifiable map must reject modification attempts");
//     }

    // ---------- ConcurrentSkipListMap non‑Comparable non‑String key ----------
//     @Test
//     void put_NonComparableKey_OnConcurrentSkipListMap_ThrowsClassCastException() {
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(new ConcurrentSkipListMap<>());
//         // does not implement Comparable
//         Object nonComparable = new Object();
//         assertThrows(ClassCastException.class, () -> cim.put(nonComparable, "valueForObject"), "ConcurrentSkipListMap requires Comparable keys; should throw ClassCastException");
//     }

    // ---------- TreeMap with incompatible comparator ----------
//     @Test
//     void put_Key_IncompatibleComparator_ThrowsClassCastException() {
//         // Comparator that expects Integer keys only
//         Comparator<Integer> intComparator = Integer::compareTo;
//         @SuppressWarnings("unchecked")
//         TreeMap<Object, String> badTreeMap = new TreeMap((Comparator) intComparator);
//         CaseInsensitiveMap<Object, String> cim = withDelegateMap(badTreeMap);
//         assertThrows(ClassCastException.class, () -> cim.put("stringKey", "value"), "Comparator expects Integer; inserting String should cause ClassCastException");
//     }
}