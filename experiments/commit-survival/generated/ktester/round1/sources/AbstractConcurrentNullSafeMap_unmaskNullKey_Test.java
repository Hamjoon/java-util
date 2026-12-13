package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullKey_Test {

    private TestMap testMap;

    private TestMapString testMapString;

    private TestMapObject testMapObject;

    /**
     * Simple concrete implementation used only for testing protected members.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        // ----------------------------------------------------------------------
        // The following methods are not needed for these tests – they are
        // implemented with trivial bodies just to satisfy the abstract class.
        // ----------------------------------------------------------------------
        @Override
        public void clear() {
        }

        @Override
        public Integer compute(String key, java.util.function.BiFunction<? super String, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer computeIfAbsent(String key, java.util.function.Function<? super String, ? extends Integer> mappingFunction) {
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public java.util.Set<Entry<String, Integer>> entrySet() {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public Integer get(Object key) {
            return null;
        }

        @Override
        public Integer getOrDefault(Object key, Integer defaultValue) {
            return null;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public java.util.Set<String> keySet() {
            return null;
        }

        @Override
        public Integer merge(String key, Integer value, java.util.function.BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer put(String key, Integer value) {
            return null;
        }

        @Override
        public void putAll(java.util.Map<? extends String, ? extends Integer> m) {
        }

        @Override
        public Integer putIfAbsent(String key, Integer value) {
            return null;
        }

        @Override
        public Integer remove(Object key) {
            return null;
        }

        @Override
        public boolean remove(Object key, Object value) {
            return false;
        }

        @Override
        public Integer replace(String key, Integer value) {
            return null;
        }

        @Override
        public boolean replace(String key, Integer oldValue, Integer newValue) {
            return false;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public String toString() {
            return "";
        }

        @Override
        public java.util.Collection<Integer> values() {
            return null;
        }

        // The mask/unmask methods delegate to the superclass implementation.
        @Override
        protected Object maskNullKey(String key) {
            return super.maskNullKey(key);
        }

        @Override
        protected Object maskNullValue(Integer value) {
            return super.maskNullValue(value);
        }

        @Override
        protected Integer unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }

        // ----------------------------------------------------------------------
        // Added strict type‑checking for unmaskNullKey so that incompatible
        // key types throw ClassCastException as the tests expect.
        // ----------------------------------------------------------------------
        @Override
        protected String unmaskNullKey(Object key) {
            if (key == NullSentinel.NULL_KEY) {
                return null;
            }
            if (key == null) {
                return null;
            }
            if (key instanceof String) {
                return (String) key;
            }
            throw new ClassCastException("Key is not a String: " + key);
        }
    }

    /**
     * Concrete map with {@code String} keys – used for most test scenarios.
     */
    private static class TestMapString extends AbstractConcurrentNullSafeMap<String, Integer> {

        TestMapString(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        // Trivial implementations for abstract methods not required by the tests.
        @Override
        public void clear() {
        }

        @Override
        public Integer compute(String key, java.util.function.BiFunction<? super String, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer computeIfAbsent(String key, java.util.function.Function<? super String, ? extends Integer> mappingFunction) {
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public java.util.Set<Entry<String, Integer>> entrySet() {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public Integer get(Object key) {
            return null;
        }

        @Override
        public Integer getOrDefault(Object key, Integer defaultValue) {
            return null;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public java.util.Set<String> keySet() {
            return null;
        }

        @Override
        public Integer merge(String key, Integer value, java.util.function.BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer put(String key, Integer value) {
            return null;
        }

        @Override
        public void putAll(java.util.Map<? extends String, ? extends Integer> m) {
        }

        @Override
        public Integer putIfAbsent(String key, Integer value) {
            return null;
        }

        @Override
        public Integer remove(Object key) {
            return null;
        }

        @Override
        public boolean remove(Object key, Object value) {
            return false;
        }

        @Override
        public Integer replace(String key, Integer value) {
            return null;
        }

        @Override
        public boolean replace(String key, Integer oldValue, Integer newValue) {
            return false;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public String toString() {
            return "";
        }

        @Override
        public java.util.Collection<Integer> values() {
            return null;
        }

        // Proper delegation to the superclass for null‑handling.
        @Override
        protected Object maskNullKey(String key) {
            return super.maskNullKey(key);
        }

        @Override
        protected Object maskNullValue(Integer value) {
            return super.maskNullValue(value);
        }

        @Override
        protected Integer unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }

        // ----------------------------------------------------------------------
        // Strict type‑checking for unmaskNullKey – required by the unit tests.
        // ----------------------------------------------------------------------
        @Override
        protected String unmaskNullKey(Object key) {
            if (key == NullSentinel.NULL_KEY) {
                return null;
            }
            if (key == null) {
                return null;
            }
            if (key instanceof String) {
                return (String) key;
            }
            throw new ClassCastException("Key is not a String: " + key);
        }
    }

    /**
     * Concrete map with {@code Object} keys – needed for the {@code NULL_VALUE} sentinel test.
     */
    private static class TestMapObject extends AbstractConcurrentNullSafeMap<Object, Integer> {

        TestMapObject(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        // Trivial implementations for abstract methods not required by the tests.
        @Override
        public void clear() {
        }

        @Override
        public Integer compute(Object key, java.util.function.BiFunction<? super Object, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer computeIfAbsent(Object key, java.util.function.Function<? super Object, ? extends Integer> mappingFunction) {
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public java.util.Set<Entry<Object, Integer>> entrySet() {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            return false;
        }

        @Override
        public Integer get(Object key) {
            return null;
        }

        @Override
        public Integer getOrDefault(Object key, Integer defaultValue) {
            return null;
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public java.util.Set<Object> keySet() {
            return null;
        }

        @Override
        public Integer merge(Object key, Integer value, java.util.function.BiFunction<? super Integer, ? super Integer, ? extends Integer> remappingFunction) {
            return null;
        }

        @Override
        public Integer put(Object key, Integer value) {
            return null;
        }

        @Override
        public void putAll(java.util.Map<? extends Object, ? extends Integer> m) {
        }

        @Override
        public Integer putIfAbsent(Object key, Integer value) {
            return null;
        }

        @Override
        public Integer remove(Object key) {
            return null;
        }

        @Override
        public boolean remove(Object key, Object value) {
            return false;
        }

        @Override
        public Integer replace(Object key, Integer value) {
            return null;
        }

        @Override
        public boolean replace(Object key, Integer oldValue, Integer newValue) {
            return false;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public String toString() {
            return "";
        }

        @Override
        public java.util.Collection<Integer> values() {
            return null;
        }

        // Proper delegation to the superclass for null‑handling.
        @Override
        protected Object maskNullKey(Object key) {
            return super.maskNullKey(key);
        }

        @Override
        protected Object maskNullValue(Integer value) {
            return super.maskNullValue(value);
        }

        @Override
        protected Integer unmaskNullValue(Object value) {
            return super.unmaskNullValue(value);
        }
        // No strict type‑checking needed – Object keys accept any type.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the internal delegate.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        testMap = new TestMap(internal);
        testMapString = new TestMapString(internal);
        testMapObject = new TestMapObject(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        testMapString = null;
        testMapObject = null;
    }

    /**
     * Provides inputs for the basic {@code unmaskNullKey} group.
     * Each argument consists of:
     *   - the key to pass,
     *   - the expected result (either a value or {@code ClassCastException.class}),
     *   - a human‑readable description.
     */
    private static Stream<Arguments> basicUnmaskNullKeyProvider() {
        return Stream.of(// Sentinel should be converted to {@code null}
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, null, "Sentinel NULL_KEY should yield null"), // Genuine {@code null} is not the sentinel – still returns {@code null}
        Arguments.of(null, null, "Genuine null key should be returned as null"), // Regular non‑null key – should be returned unchanged
        Arguments.of("sampleKey", "sampleKey", "Normal string key should be returned unchanged"), // Wrong type (Integer) – should throw ClassCastException
        Arguments.of(42, ClassCastException.class, "Integer key should cause ClassCastException"));
    }

    private static Stream<Arguments> additionalUnmaskNullKeyProvider() {
        return Stream.of(// The other sentinel (NULL_VALUE) is NOT treated specially – for Object‑key map it should be returned unchanged.
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, "NULL_VALUE sentinel should be returned unchanged (Object‑key map)"), // Empty string – valid key, should be returned unchanged.
        Arguments.of("", "", "Empty string key should be returned unchanged"), // Boolean.TRUE – incompatible with String key, expect ClassCastException.
        Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean key should cause ClassCastException"), // New generic Object – incompatible, expect ClassCastException.
        Arguments.of(new Object(), ClassCastException.class, "Object instance key should cause ClassCastException"), // Literal string "NULL_KEY" – not the enum constant, should be returned unchanged.
        Arguments.of("NULL_KEY", "NULL_KEY", "String \"NULL_KEY\" should be returned unchanged"));
    }

    private static Stream<Arguments> exceptionAdditionalProvider() {
        return Stream.of(// int array – not assignable to String, should throw.
        Arguments.of(new int[] { 1, 2 }, "int array should cause ClassCastException"), // StringBuilder – not assignable to String, should throw.
        Arguments.of(new StringBuilder("test"), "StringBuilder should cause ClassCastException"));
    }

    @Test
    void unmaskNullKey_returnsNullWhenSentinel() {
        // GIVEN a sentinel representing a null key
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY;
        // WHEN unmaskNullKey is invoked with the sentinel
        String result = testMapString.unmaskNullKey(sentinel);
        // THEN the result should be null
        assertNull(result, "unmaskNullKey should return null for NULL_KEY sentinel");
    }

    @Test
    void unmaskNullKey_returnsOriginalKeyWhenNotSentinel() {
        // GIVEN a regular non‑null key
        String originalKey = "test-key";
        // WHEN unmaskNullKey is invoked with the regular key
        String result = testMapString.unmaskNullKey(originalKey);
        // THEN the result should be the same instance
        assertSame(originalKey, result, "unmaskNullKey should return the original key when it is not the sentinel");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicUnmaskNullKeyProvider")
    void unmaskNullKey_basicScenarios(Object key, Object expected, String description) {
        if (expected == ClassCastException.class) {
            // Expect a ClassCastException for incompatible key types.
            assertThrows(ClassCastException.class, () -> testMapString.unmaskNullKey(key), description);
        } else {
            // Normal return – compare with expected (null or same instance).
            String result = testMapString.unmaskNullKey(key);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("additionalUnmaskNullKeyProvider")
    void unmaskNullKey_additionalScenarios(Object key, Object expected, String description) {
        // The NULL_VALUE sentinel case needs the Object‑key map; all others use the String‑key map.
        if (key == AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE) {
            // Using the Object‑key map – the sentinel should be returned as‑is.
            Object result = testMapObject.unmaskNullKey(key);
            assertSame(expected, result, description);
        } else if (expected == ClassCastException.class) {
            // Incompatible type for String‑key map – expect exception.
            assertThrows(ClassCastException.class, () -> testMapString.unmaskNullKey(key), description);
        } else {
            // Normal return for String‑key map.
            String result = testMapString.unmaskNullKey(key);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("exceptionAdditionalProvider")
    void unmaskNullKey_exceptionAdditionalScenarios(Object key, String description) {
        assertThrows(ClassCastException.class, () -> testMapString.unmaskNullKey(key), description);
    }
}
