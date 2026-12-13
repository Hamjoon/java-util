package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_merge_Test {

    private TestMap<String, String> map;

    /**
     * Simple concrete implementation used only for testing with {@code String} values.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Concrete implementation for {@code Integer} values – needed for type‑mismatch tests.
     */
    private static class TestMapInt<K> extends AbstractConcurrentNullSafeMap<K, Integer> {

        TestMapInt() {
            super(new ConcurrentHashMap<>());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean map.
        map.clear();
    }

    static Stream<Arguments> nullArgumentProvider() {
        BiFunction<String, String, String> validFn = (v1, v2) -> v1 + v2;
        return Stream.of(Arguments.of("remappingFunction is null", "anyKey", "42", null, NullPointerException.class), Arguments.of("value is null", "anyKey", null, validFn, NullPointerException.class));
    }

    static Stream<Arguments> absentKeyProvider() {
        BiFunction<Integer, Integer, Integer> add = (v1, v2) -> v1 + v2;
        return Stream.of(Arguments.of("Absent non‑null key", "newKey", 10, add), Arguments.of("Absent null key", null, 5, add));
    }

    static Stream<Arguments> presentKeyNonNullProvider() {
        BiFunction<Integer, Integer, Integer> multiply = (oldV, newV) -> oldV * newV;
        BiFunction<Integer, Integer, Integer> subtract = (oldV, newV) -> oldV - newV;
        return Stream.of(Arguments.of("Existing key with multiplication", "existingKey", 4, 3, multiply, 12), Arguments.of("Null key with subtraction", null, 5, 7, subtract, -2));
    }

    static Stream<Arguments> remapReturnsNullProvider() {
        BiFunction<Integer, Integer, Integer> returnsNull = (oldV, newV) -> null;
        return Stream.of(Arguments.of("Removal of existing key", "removeKey", 1, 99, returnsNull), Arguments.of("Removal of null key", null, 42, 1, returnsNull));
    }

    static Stream<Arguments> maskingBehaviorProvider() {
        BiFunction<Integer, Integer, Integer> keepFirst = (v1, v2) -> v1;
        BiFunction<Integer, Integer, Integer> keepSecond = (v1, v2) -> v2;
        return Stream.of(Arguments.of("Masking check with regular key", "maskKey", 0, keepFirst, 0), Arguments.of("Masking check with null key", null, 123, keepSecond, 123));
    }

    @Test
    void mergeAddsValueWhenKeyAbsent() {
        // given
        String key = "alpha";
        String value = "first";
        // when
        String result = map.merge(key, value, (oldV, newV) -> oldV + newV);
        // then
        assertEquals(value, result, "merge should return the supplied value when key is absent");
        assertEquals(value, map.get(key), "map should contain the new entry");
    }

    @Test
    void mergeCombinesExistingAndNewValues() {
        // given
        String key = "beta";
        map.put(key, "old");
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + "+" + v2;
        // when
        String result = map.merge(key, "new", concat);
        // then
        assertEquals("old+new", result, "remapping function should be applied to existing and new values");
        assertEquals("old+new", map.get(key), "result of remapping should replace the previous value");
    }

    @Test
    void mergeRemappingFunctionReturnsNullRemovesEntry() {
        // given
        String key = "gamma";
        map.put(key, "toBeRemoved");
        BiFunction<String, String, String> returnsNull = (v1, v2) -> null;
        // when
        String result = map.merge(key, "any", returnsNull);
        // then
        assertNull(result, "merge should return null when remapping function returns null");
        assertFalse(map.containsKey(key), "key should be removed from the map");
    }

    @Test
    void mergeThrowsNPEWhenRemappingFunctionIsNull() {
        // given
        String key = "delta";
        String value = "value";
        // when / then
        assertThrows(NullPointerException.class, () -> map.merge(key, value, null), "merge must reject a null remapping function");
    }

    @Test
    void mergeThrowsNPEWhenValueIsNull() {
        // given
        String key = "epsilon";
        BiFunction<String, String, String> concat = (v1, v2) -> v1 + v2;
        // when / then
        assertThrows(NullPointerException.class, () -> map.merge(key, null, concat), "merge must reject a null value");
    }

    @Test
    void mergeHandlesNullKeyCorrectly() {
        // given
        String value = "nullKeyValue";
        // just keep the new value
        BiFunction<String, String, String> identity = (v1, v2) -> v2;
        // when
        String result = map.merge(null, value, identity);
        // then
        assertEquals(value, result, "merge should store and return the value for a null key");
        assertEquals(value, map.get(null), "map must retrieve the value using a null key");
    }

    /**
     * ---------- Null checks on arguments ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullArgumentProvider")
    void mergeNullArgumentChecks(String displayName, String key, String value, BiFunction<?, ?, ?> fn, Class<? extends Throwable> expectedException) {
        // The map instance is already created in @BeforeEach.
        assertThrows(expectedException, () -> map.merge(key, value, (BiFunction<String, String, String>) fn), "Expected " + expectedException.getSimpleName() + " for null argument validation");
    }

    /**
     * ---------- Merge when key is absent ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("absentKeyProvider")
    void mergeWhenKeyAbsent(String description, String key, Integer value, BiFunction<Integer, Integer, Integer> fn) {
        TestMapInt<String> intMap = new TestMapInt<>();
        Integer result = intMap.merge(key, value, fn);
        assertEquals(value, result, description);
        assertEquals(value, intMap.get(key), "Map must contain the supplied value after merge");
    }

    /**
     * ---------- Merge when key is present and remapping returns non‑null ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("presentKeyNonNullProvider")
    void mergeWhenKeyPresentReturnsValue(String description, String key, Integer existing, Integer supplied, BiFunction<Integer, Integer, Integer> fn, Integer expected) {
        TestMapInt<String> intMap = new TestMapInt<>();
        // pre‑populate the map (use the public API so masking is applied)
        intMap.put(key, existing);
        Integer result = intMap.merge(key, supplied, fn);
        assertEquals(expected, result, description);
        assertEquals(expected, intMap.get(key), "Map entry must be updated to the new value");
    }

    /**
     * ---------- Merge when remapping returns null (entry removal) ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("remapReturnsNullProvider")
    void mergeRemappingReturnsNullRemovesEntry(String description, String key, Integer existing, Integer supplied, BiFunction<Integer, Integer, Integer> fn) {
        TestMapInt<String> intMap = new TestMapInt<>();
        intMap.put(key, existing);
        Integer result = intMap.merge(key, supplied, fn);
        assertNull(result, description);
        assertFalse(intMap.containsKey(key), "Key must be removed when remapping returns null");
    }

    /**
     * ---------- Verification of masking/unmasking behavior ----------
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("maskingBehaviorProvider")
    void mergeMaskingBehavior(String description, String key, Integer value, BiFunction<Integer, Integer, Integer> fn, Integer expected) {
        TestMapInt<String> intMap = new TestMapInt<>();
        Integer result = intMap.merge(key, value, fn);
        assertEquals(expected, result, description);
        // After merge, a direct get must return the original (unmasked) value.
        assertEquals(expected, intMap.get(key), "get() must return the unmasked value after merge");
    }

    /**
     * ---------- Remapping function throws exception ----------
     */
    @Test
    void mergeRemappingFunctionThrowsException() {
        TestMapInt<String> intMap = new TestMapInt<>();
        intMap.put("exKey", 5);
        BiFunction<Integer, Integer, Integer> exploding = (oldV, newV) -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intMap.merge("exKey", 3, exploding), "Exception from remapping function must be propagated");
        assertEquals("boom", ex.getMessage());
        // Verify that the map entry was not altered.
        assertEquals(5, intMap.get("exKey"));
    }

    /**
     * ---------- Existing entry with incompatible value type ----------
     */
    @Test
    void mergeFailsWhenStoredValueHasWrongType() {
        TestMapInt<String> intMap = new TestMapInt<>();
        // Directly inject a String into the internal map to simulate a type mismatch.
        // raw insertion bypasses masking
        intMap.internalMap.put("badKey", "stringValue");
        BiFunction<Integer, Integer, Integer> add = (v1, v2) -> v1 + v2;
        assertThrows(ClassCastException.class, () -> intMap.merge("badKey", 10, add), "A ClassCastException must be thrown when the existing value cannot be cast to V");
    }

    /**
     * ---------- Remapping function returns incompatible type ----------
     */
    @Test
    void mergeFailsWhenRemappingReturnsWrongType() {
        TestMapInt<String> intMap = new TestMapInt<>();
        intMap.put("typeKey", 4);
        // Remapping returns a String instead of Integer.
        BiFunction<Integer, Integer, String> wrongReturn = (oldV, newV) -> "notAnInt";
        // The compile‑time type of the BiFunction is forced via a cast.
        @SuppressWarnings("unchecked")
        BiFunction<Integer, Integer, Integer> broken = (BiFunction<Integer, Integer, Integer>) (BiFunction<?, ?, ?>) wrongReturn;
        assertThrows(ClassCastException.class, () -> intMap.merge("typeKey", 4, broken), "A ClassCastException must be thrown when the remapping function returns an incompatible type");
    }
}
