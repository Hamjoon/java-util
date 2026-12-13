package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_toString_Test {

    private static final String KEY_ONE = "one";

    private static final String KEY_TWO = "two";

    private static final String KEY_THREE = "three";

    private NavigableMap<String, Integer> underlyingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * Simple POJO with a custom toString().
     */
    private static final class CustomObject {

        private final String name;

        CustomObject(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomObject[name=" + name + "]";
        }
    }

    /**
     * Key whose toString() deliberately throws.
     */
    private static final class BadKey {

        @Override
        public String toString() {
            throw new RuntimeException("BadKey toString failure");
        }
    }

    /**
     * Value whose toString() deliberately throws.
     */
    private static final class BadValue {

        @Override
        public String toString() {
            throw new RuntimeException("BadValue toString failure");
        }
    }

    /**
     * Key object with a stable toString() used for custom key tests.
     */
    private static final class KeyObj {

        @Override
        public String toString() {
            return "KeyObj";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete implementation that SealableNavigableMap expects.
        underlyingMap = new ConcurrentNavigableMapNullSafe<>();
        underlyingMap.put(KEY_ONE, 1);
        underlyingMap.put(KEY_TWO, 2);
        underlyingMap.put(KEY_THREE, 3);
        // Create the SealableNavigableMap wrapper.
        sealableMap = new SealableNavigableMap<>(underlyingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        underlyingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /* --------------------------------------------------------------
     *  Basic scenarios – parameterized tests
     * -------------------------------------------------------------- */
    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// empty map
        Arguments.of(new TreeMap<>(), "{}", "An empty underlying NavigableMap should produce the string representation \"{}\"."), // single entry
        Arguments.of(mapOf(entry("a", 1)), "{a=1}", "A map containing a single entry (key \"a\", value 1) should return \"{a=1}\"."), // multiple entries (natural order)
        Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "{a=1, b=2, c=3}", "A map with multiple entries should be ordered according to the natural ordering of the keys and formatted as \"{a=1, b=2, c=3}\"."), // null value
        Arguments.of(mapOf(entry("a", null)), "{a=null}", "A map that stores a null value for a key should include the literal \"null\" in the string representation."), // custom object value
        Arguments.of(mapOf(entry("custom", new CustomObject("Bob"))), "{custom=CustomObject[name=Bob]}", "When the map holds a custom object as a value, its own toString() implementation should be used in the map's string representation."));
    }

    /* --------------------------------------------------------------
     *  Helper utilities for building test maps
     * -------------------------------------------------------------- */
    private static <K, V> Map.Entry<K, V> entry(K k, V v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    @Test
    void testToStringMatchesUnderlyingMap() {
        // The toString of the wrapper should be identical to the underlying map's toString.
        assertEquals(underlyingMap.toString(), sealableMap.toString(), "toString() should delegate to the underlying NavigableMap");
    }

    @Test
    void testToStringReflectsMutationsWhenUnsealed() {
        // Add a new entry while the map is unsealed.
        sealableMap.put("four", 4);
        // keep the reference in sync for expected value
        underlyingMap.put("four", 4);
        assertEquals(underlyingMap.toString(), sealableMap.toString(), "toString() must reflect mutations performed while unsealed");
    }

    @Test
    void testToStringReflectsMutationsWhenSealed() {
        // Seal the map – mutations are prohibited, but the existing content should still be shown.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("five", 5), "Mutations must be blocked when sealed");
        // The string representation must remain unchanged.
        assertEquals(underlyingMap.toString(), sealableMap.toString(), "toString() must still reflect the current (unchanged) map when sealed");
    }

    @Test
    void testToStringOnEmptyMap() {
        // Create an empty SealableNavigableMap.
        NavigableMap<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptyWrapper = new SealableNavigableMap<>(empty, sealedSupplier);
        assertEquals(empty.toString(), emptyWrapper.toString(), "Empty map's toString() should be equal to \"{}\"");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicScenariosProvider")
    void testToStringBasicScenarios(NavigableMap<String, Object> map, String expected, String description) {
        // Wrap the supplied map with a sealed wrapper (unsealed state is irrelevant for toString).
        SealableNavigableMap<String, Object> wrapper = new SealableNavigableMap<>(map, () -> false);
        assertEquals(expected, wrapper.toString(), "toString() did not match expected representation for case: " + description);
    }

    /* --------------------------------------------------------------
     *  Custom comparator ordering
     * -------------------------------------------------------------- */
    @Test
    void testToStringCustomComparatorOrdering() {
        // Reverse order comparator.
        NavigableMap<String, Integer> reverseMap = new TreeMap<>(Comparator.reverseOrder());
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(reverseMap, () -> false);
        assertEquals("{c=3, b=2, a=1}", wrapper.toString(), "A TreeMap with a reverse-order Comparator should produce a string representation ordered accordingly.");
    }

    /* --------------------------------------------------------------
     *  Null key handling (Comparator that permits null)
     * -------------------------------------------------------------- */
    @Test
    void testToStringNullKeyHandling() {
        Comparator<String> nullFriendly = Comparator.nullsFirst(Comparator.naturalOrder());
        NavigableMap<String, Integer> map = new TreeMap<>(nullFriendly);
        map.put(null, 0);
        map.put("a", 1);
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(map, () -> false);
        assertEquals("{null=0, a=1}", wrapper.toString(), "When a Comparator that permits null keys is used, the null key should appear first.");
    }

    /* --------------------------------------------------------------
     *  Mutability after modifications
     * -------------------------------------------------------------- */
    @Test
    void testToStringReflectsMutationsAfterRemoval() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.remove("a");
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(map, () -> false);
        assertEquals("{b=2}", wrapper.toString(), "After removing an entry, toString() must reflect the current state of the underlying map.");
    }

    /* --------------------------------------------------------------
     *  Nested map values
     * -------------------------------------------------------------- */
    @Test
    void testToStringNestedMapValues() {
        Map<String, Integer> inner = new LinkedHashMap<>();
        inner.put("x", 10);
        inner.put("y", 20);
        NavigableMap<String, Object> outer = new TreeMap<>();
        outer.put("inner", inner);
        SealableNavigableMap<String, Object> wrapper = new SealableNavigableMap<>(outer, () -> false);
        assertEquals("{inner={x=10, y=20}}", wrapper.toString(), "The string representation should embed the inner map's toString output.");
    }

    /* --------------------------------------------------------------
     *  Custom key object with its own toString()
     * -------------------------------------------------------------- */
    @Test
    void testToStringCustomKeyObject() {
        NavigableMap<KeyObj, Integer> map = new TreeMap<>(Comparator.comparing(KeyObj::toString));
        map.put(new KeyObj(), 5);
        SealableNavigableMap<KeyObj, Integer> wrapper = new SealableNavigableMap<>(map, () -> false);
        assertEquals("{KeyObj=5}", wrapper.toString(), "Custom key object's toString() should be used as the key representation.");
    }

    /* --------------------------------------------------------------
     *  Null underlying map – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void testToStringNullUnderlyingMap() {
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, wrapper::toString, "Constructing with a null underlying map should result in NPE when toString() is called.");
    }

    /* --------------------------------------------------------------
     *  Key's toString throws RuntimeException – exception propagation
     * -------------------------------------------------------------- */
    @Test
    void testToStringKeyToStringThrowsException() {
        // TreeMap with a normal comparator (keys must be comparable)
        NavigableMap<BadKey, Integer> map = new TreeMap<>(Comparator.comparingInt(BadKey::hashCode));
        map.put(new BadKey(), 1);
        SealableNavigableMap<BadKey, Integer> wrapper = new SealableNavigableMap<>(map, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, wrapper::toString, "Exception from a key's toString() should propagate.");
        assertEquals("BadKey toString failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Value's toString throws RuntimeException – exception propagation
     * -------------------------------------------------------------- */
    @Test
    void testToStringValueToStringThrowsException() {
        NavigableMap<String, BadValue> map = new TreeMap<>();
        map.put("bad", new BadValue());
        SealableNavigableMap<String, BadValue> wrapper = new SealableNavigableMap<>(map, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, wrapper::toString, "Exception from a value's toString() should propagate.");
        assertEquals("BadValue toString failure", ex.getMessage());
    }

    /* --------------------------------------------------------------
     *  Underlying map's toString throws ConcurrentModificationException
     * -------------------------------------------------------------- */
    @Test
    void testToStringUnderlyingMapThrowsCME() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> faultyMap = mock(NavigableMap.class);
        when(faultyMap.toString()).thenThrow(new ConcurrentModificationException("Simulated CME"));
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(faultyMap, () -> false);
        assertThrows(ConcurrentModificationException.class, wrapper::toString, "ConcurrentModificationException from the underlying map's toString() should propagate.");
    }

    /* --------------------------------------------------------------
     *  Self‑referential map causing StackOverflowError
     * -------------------------------------------------------------- */
    @Test
    void testToStringSelfReferentialMap() {
        NavigableMap<String, Object> map = new TreeMap<>();
        // map contains itself as a value
        map.put("self", map);
        SealableNavigableMap<String, Object> wrapper = new SealableNavigableMap<>(map, () -> false);
        assertThrows(StackOverflowError.class, wrapper::toString, "Self‑referential map should cause StackOverflowError when toString() is invoked.");
    }

    @SafeVarargs
    private static <K, V> NavigableMap<K, V> mapOf(Map.Entry<K, V>... entries) {
        NavigableMap<K, V> map = new TreeMap<>();
        for (Map.Entry<K, V> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
        return map;
    }
}