package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Comparator;
import java.util.Collections;
import java.util.Locale;
import java.util.stream.Stream;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_copy_Test {

    /**
     * Simple subclass that exposes the protected copy method for testing.
     *
     * The original {@code copy} method in {@link CaseInsensitiveMap} is declared as
     * {@code protected Map<K,V> copy(Map<K,V> source, Map<K,V> dest)}.  The test suite
     * needs to invoke this method with a variety of map implementations whose
     * generic types do not necessarily match the {@code K,V} parameters of the
     * concrete {@code CaseInsensitiveMap} instance (e.g. {@code Map<Object,Integer>}
     * or {@code ConcurrentNavigableMap<Object,String>}).
     *
     * To avoid a flood of unchecked‑conversion warnings in the test code we
     * provide a thin wrapper that uses raw types and performs the necessary
     * casts internally.  This keeps the production code unchanged while allowing
     * the tests to compile and run.
     */
    private static class TestableCaseInsensitiveMap<K, V> extends CaseInsensitiveMap<K, V> {

        @SuppressWarnings({ "unchecked", "rawtypes" })
        public Map copyPublic(Map source, Map dest) {
            // The super method expects Map<K,V> arguments; casting to raw Map satisfies the compiler.
            return super.copy((Map) source, (Map) dest);
        }
    }

    /**
     * Wrapper for a {@link String} that implements case‑insensitive equality,
     * hash code and ordering while preserving the original string value.
     */
    private static final class CaseInsensitiveString implements Comparable<Object> {

        /**
         * the original string supplied by the user (kept for reflection tests)
         */
        private final String original;

        /**
         * cached lower‑case representation used for comparisons
         */
        private final String lower;

        CaseInsensitiveString(String original) {
            this.original = original;
            this.lower = original.toLowerCase(Locale.ROOT);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return lower.equals(((CaseInsensitiveString) o).lower);
            if (o instanceof String)
                return lower.equals(((String) o).toLowerCase(Locale.ROOT));
            return false;
        }

        @Override
        public int hashCode() {
            return lower.hashCode();
        }

        /**
         * Implements {@link Comparable} so that a {@link TreeMap} can store mixed
         * key types without throwing {@code ClassCastException}.  The comparison
         * is performed on the lower‑case string representation of the key.
         *
         * @param o the object to compare with
         * @return a negative integer, zero, or a positive integer as this object
         *         is less than, equal to, or greater than {@code o}
         */
        @Override
        public int compareTo(Object o) {
            if (o instanceof CaseInsensitiveString)
                return lower.compareTo(((CaseInsensitiveString) o).lower);
            if (o instanceof String)
                return lower.compareTo(((String) o).toLowerCase(Locale.ROOT));
            // Fallback: compare the lower‑case string with the other object's
            // string representation (also lower‑cased).  This guarantees that
            // any two keys are mutually comparable, which is required by
            // TreeMap when no explicit Comparator is supplied.
            return lower.compareTo(o.toString().toLowerCase(Locale.ROOT));
        }

        @Override
        public String toString() {
            return original;
        }
    }

    /**
     * Checks that the supplied key is a CaseInsensitiveString (by class name).
     */
    private static void assertCaseInsensitiveStringKey(Object key) {
        assertNotNull(key, "Key must not be null");
        String className = key.getClass().getSimpleName();
        assertTrue(className.contains("CaseInsensitiveString"),
                "Key class name should contain 'CaseInsensitiveString' but was: " + className);
    }

    /**
     * Data for plain String keys – they must be wrapped.
     */
    private static Stream<Arguments> stringKeyProvider() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Apple", 1);
        source.put("Banana", 2);
        return Stream.of(Arguments.of(source));
    }

    /**
     * Data for already‑wrapped keys – they must stay unchanged.
     */
    private static Stream<Arguments> alreadyWrappedProvider() {
        Object ciApple = newCaseInsensitiveString("Apple");
        Object ciBanana = newCaseInsensitiveString("Banana");
        Map<Object, Integer> source = new HashMap<>();
        source.put(ciApple, 1);
        source.put(ciBanana, 2);
        return Stream.of(Arguments.of(source));
    }

    /**
     * Data for non‑String keys – they must be passed through unchanged.
     */
    private static Stream<Arguments> nonStringKeyProvider() {
        Map<Integer, String> source = new HashMap<>();
        source.put(10, "Ten");
        source.put(20, "Twenty");
        return Stream.of(Arguments.of(source));
    }

    /**
     * Mixed key types (String, already wrapped, Integer).
     */
    private static Stream<Arguments> mixedKeyProvider() {
        Map<Object, String> source = new LinkedHashMap<>();
        source.put("Apple", "Red");
        source.put(newCaseInsensitiveString("Banana"), "Yellow");
        source.put(42, "Answer");
        return Stream.of(Arguments.of(source));
    }

    /**
     * Helper to retrieve the original String from a CaseInsensitiveString instance via reflection.
     */
    private static Object invokeOriginal(Object ciString) {
        try {
            return ciString.getClass().getDeclaredField("original").get(ciString);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void copyWrapsStringKeysIntoCaseInsensitiveString() {
        // GIVEN: a source CaseInsensitiveMap with a String key
        TestableCaseInsensitiveMap<String, Integer> source = new TestableCaseInsensitiveMap<>();
        source.put("TeStKey", 42);
        // AND: an empty destination map (plain HashMap)
        Map<String, Integer> dest = new HashMap<>();
        // WHEN: copy is invoked
        source.copyPublic(source, dest);
        // THEN: the destination contains exactly one entry
        assertEquals(1, dest.size());
        // The key stored in the destination should NOT be a plain String
        Object storedKey = dest.keySet().iterator().next();
        assertNotNull(storedKey);
        assertFalse(storedKey instanceof String, "Key should be wrapped, not a plain String");
        // The class name should contain 'CaseInsensitiveString'
        String className = storedKey.getClass().getSimpleName();
        assertTrue(className.contains("CaseInsensitiveString"),
                "Key class name should indicate a CaseInsensitiveString, but was: " + className);
        // The value must be copied correctly
        assertEquals(42, dest.get(storedKey));
    }

    @Test
    void copyPreservesNonStringKeysUnchanged() {
        // GIVEN: a source map with a non‑String key (Integer)
        Map<Integer, String> source = new HashMap<>();
        source.put(123, "value");
        // AND: a destination map
        Map<Integer, String> dest = new HashMap<>();
        // WHEN: copy is invoked via a TestableCaseInsensitiveMap instance
        TestableCaseInsensitiveMap<Integer, String> map = new TestableCaseInsensitiveMap<>();
        map.copyPublic(source, dest);
        // THEN: the key is the same Integer instance (identity)
        assertEquals(1, dest.size());
        Integer storedKey = dest.keySet().iterator().next();
        assertSame(123, storedKey);
        assertEquals("value", dest.get(storedKey));
    }

    @Test
    void copyHandlesCaseInsensitiveEntryWithoutDoubleWrapping() {
        // GIVEN: a source CaseInsensitiveMap (which yields CaseInsensitiveEntry objects)
        TestableCaseInsensitiveMap<String, String> source = new TestableCaseInsensitiveMap<>();
        source.put("MixedCase", "data");
        // AND: a destination map
        Map<String, String> dest = new HashMap<>();
        // WHEN: copy is performed
        source.copyPublic(source, dest);
        // THEN: the key stored in the destination is the original CaseInsensitiveString,
        //       not a newly wrapped instance (i.e., class name still contains CaseInsensitiveString)
        assertEquals(1, dest.size());
        Object storedKey = dest.keySet().iterator().next();
        assertNotNull(storedKey);
        assertTrue(storedKey.getClass().getSimpleName().contains("CaseInsensitiveString"));
        assertEquals("data", dest.get(storedKey));
    }

    /**
     * Returns a new instance of the private inner class CaseInsensitiveString.
     */
//     @SuppressWarnings("unchecked")
//     private static <T> T newCaseInsensitiveString(String value) {
//         try {
//             Class<?> inner = Class.forName("com.cedarsoftware.util.CaseInsensitiveMap$CaseInsensitiveString");
//             Constructor<?> ctor = inner.getDeclaredConstructor(String.class);
//             ctor.setAccessible(true);
//             return (T) ctor.newInstance(value);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    @ParameterizedTest(name = "[{index}] copy_WithStringKeys_WrapsIntoCaseInsensitiveString")
    @MethodSource("stringKeyProvider")
    void copy_WithStringKeys_WrapsIntoCaseInsensitiveString(Map<String, Integer> source) {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> dest = new HashMap<>();
        map.copyPublic(source, dest);
        assertEquals(2, dest.size(), "Destination must contain two entries");
        for (Map.Entry<Object, Integer> e : dest.entrySet()) {
            assertCaseInsensitiveStringKey(e.getKey());
            // value must match the original
            assertTrue(source.containsValue(e.getValue()));
        }
    }

    @ParameterizedTest(name = "[{index}] copy_WithCaseInsensitiveStringKeys_LeavesUnchanged")
    @MethodSource("alreadyWrappedProvider")
    void copy_WithCaseInsensitiveStringKeys_LeavesUnchanged(Map<Object, Integer> source) {
        TestableCaseInsensitiveMap<Object, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> dest = new HashMap<>();
        map.copyPublic(source, dest);
        assertEquals(2, dest.size(), "Destination must contain two entries");
        for (Map.Entry<Object, Integer> e : dest.entrySet()) {
            // key must still be a CaseInsensitiveString (no double‑wrap)
            assertCaseInsensitiveStringKey(e.getKey());
            // value must be identical
            assertTrue(source.containsValue(e.getValue()));
        }
    }

    @ParameterizedTest(name = "[{index}] copy_WithNonStringKeys_PassesThrough")
    @MethodSource("nonStringKeyProvider")
    void copy_WithNonStringKeys_PassesThrough(Map<Integer, String> source) {
        TestableCaseInsensitiveMap<Integer, String> map = new TestableCaseInsensitiveMap<>();
        Map<Integer, String> dest = new HashMap<>();
        map.copyPublic(source, dest);
        assertEquals(source, dest, "Destination map should be equal to source for non‑String keys");
    }

    @Test
    void copy_WithCaseInsensitiveEntry_UsesOriginalKey() {
        // Build a source CaseInsensitiveMap – its entrySet yields CaseInsensitiveEntry objects
        TestableCaseInsensitiveMap<String, Integer> source = new TestableCaseInsensitiveMap<>();
        source.put("Apple", 5);
        Map<Object, Integer> dest = new HashMap<>();
        source.copyPublic(source, dest);
        assertEquals(1, dest.size());
        Object key = dest.keySet().iterator().next();
        assertCaseInsensitiveStringKey(key);
        assertEquals(5, dest.get(key));
    }

    @ParameterizedTest(name = "[{index}] copy_WithMixedKeyTypes_MaintainsCorrectWrapping")
    @MethodSource("mixedKeyProvider")
    void copy_WithMixedKeyTypes_MaintainsCorrectWrapping(Map<Object, String> source) {
        TestableCaseInsensitiveMap<Object, String> map = new TestableCaseInsensitiveMap<>();
        Map<Object, String> dest = new TreeMap<>();
        map.copyPublic(source, dest);
        assertEquals(3, dest.size());
        // Verify each expected key type
        for (Map.Entry<Object, String> e : dest.entrySet()) {
            Object key = e.getKey();
            String value = e.getValue();
            if (value.equals("Red")) {
                assertCaseInsensitiveStringKey(key);
                assertEquals("Apple", ((String) invokeOriginal(key)));
            } else if (value.equals("Yellow")) {
                assertCaseInsensitiveStringKey(key);
                assertEquals("Banana", ((String) invokeOriginal(key)));
            } else if (value.equals("Answer")) {
                assertTrue(key instanceof Integer);
                assertEquals(42, key);
            }
        }
    }

    @Test
    void copy_WithNullValue_CopiesNull() {
        Map<String, Object> source = new HashMap<>();
        source.put("Key", null);
        TestableCaseInsensitiveMap<String, Object> map = new TestableCaseInsensitiveMap<>();
        Map<Object, Object> dest = new HashMap<>();
        map.copyPublic(source, dest);
        assertEquals(1, dest.size());
        Object key = dest.keySet().iterator().next();
        assertCaseInsensitiveStringKey(key);
        assertNull(dest.get(key), "Null value must be preserved");
    }

    @Test
    void copy_WithEmptySource_ReturnsEmptyDest() {
        Map<String, Integer> source = new HashMap<>();
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> dest = new HashMap<>();
        map.copyPublic(source, dest);
        assertTrue(dest.isEmpty(), "Destination must remain empty when source is empty");
    }

//     @Test
//     void copy_WithConcurrentMap_DestinationReceivesAllEntries() {
//         ConcurrentMap<String, String> source = new ConcurrentHashMap<>();
//         source.put("One", "1");
//         source.put("Two", "2");
//         TestableCaseInsensitiveMap<String, String> map = new TestableCaseInsensitiveMap<>();
//         ConcurrentNavigableMap<Object, String> dest = new ConcurrentSkipListMap<>();
//         map.copyPublic(source, dest);
//         assertEquals(2, dest.size());
//         for (Object key : dest.keySet()) {
//             assertCaseInsensitiveStringKey(key);
//         }
//         assertEquals("1", dest.get(dest.keySet()
//                 .stream()
//                 .filter(k -> ((String) invokeOriginal(k)).equalsIgnoreCase("One"))
//                 .findFirst()
//                 .orElseThrow()));
//         assertEquals("2", dest.get(dest.keySet()
//                 .stream()
//                 .filter(k -> ((String) invokeOriginal(k)).equalsIgnoreCase("Two"))
//                 .findFirst()
//                 .orElseThrow()));
//     }

    @Test
    void copy_NullSource_ThrowsNullPointerException() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> dest = new HashMap<>();
        assertThrows(NullPointerException.class, () -> map.copyPublic(null, dest),
                "copy should throw NPE when source is null");
    }

    @Test
    void copy_NullDestination_ThrowsNullPointerException() {
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<String, Integer> source = new HashMap<>();
        source.put("One", 1);
        assertThrows(NullPointerException.class, () -> map.copyPublic(source, null),
                "copy should throw NPE when destination is null");
    }

    @Test
    void copy_NullKeyInDestinationMap_ThrowsNullPointerException() {
        Map<String, Integer> source = new HashMap<>();
        // null key
        source.put(null, 42);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        TreeMap<Object, Integer> dest = new TreeMap<>();
        assertThrows(NullPointerException.class, () -> map.copyPublic(source, dest),
                "Copying a null key into a TreeMap must raise NPE");
    }

    @Test
    void copy_UnmodifiableDestination_ThrowsUnsupportedOperationException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Apple", 5);
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        Map<Object, Integer> dest = Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> map.copyPublic(source, dest),
                "Putting into an unmodifiable map must raise UOE");
    }

    @Test
    void copy_IncompatibleKeyType_ThrowsClassCastException() {
        Map<String, Integer> source = new HashMap<>();
        source.put("Apple", 5);
        // TreeMap that expects Integer keys (comparator will cast)
        TreeMap<Integer, Integer> dest = new TreeMap<>(Comparator.comparingInt(Integer::intValue));
        TestableCaseInsensitiveMap<String, Integer> map = new TestableCaseInsensitiveMap<>();
        assertThrows(ClassCastException.class, () -> map.copyPublic(source, (Map) dest),
                "Incompatible key type should cause ClassCastException");
    }
}