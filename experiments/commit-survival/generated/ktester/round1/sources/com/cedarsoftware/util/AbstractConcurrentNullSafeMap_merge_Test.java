package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_merge_Test {

    private TestMap map;

    private ConcurrentMap<Object, Object> internalMap;

    private StringMap stringMap;

    private IntegerMap intMap;

    // a real ConcurrentHashMap
    private ConcurrentMap<Object, Object> realInternalMap;

    @Mock
    private ConcurrentMap<Object, Object> // injected by Mockito
    mockInternalMap;

    /**
     * Simple concrete implementation used only for testing the abstract class.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Simple {@code String → String} map – already used in the original test class.
     */
    private static final class StringMap extends AbstractConcurrentNullSafeMap<String, String> {

        StringMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * {@code String → Integer} map – needed for arithmetic‑related test cases.
     */
    private static final class IntegerMap extends AbstractConcurrentNullSafeMap<String, Integer> {

        IntegerMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap so that the default masking logic (which only
        // touches nulls) does not interfere with our non‑null test data.
        internalMap = new ConcurrentHashMap<>();
        map = new TestMap(internalMap);
        realInternalMap = new ConcurrentHashMap<>();
        stringMap = new StringMap(realInternalMap);
        intMap = new IntegerMap(realInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        internalMap.clear();
        realInternalMap.clear();
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of("epsilon", null, (BiFunction<Integer, Integer, Integer>) (o, n) -> o, NullPointerException.class), Arguments.of("zeta", 1, null, NullPointerException.class));
    }

    @Test
    void merge_NullRemappingFunction_throwsNPE() {
        assertThrows(NullPointerException.class, () -> map.merge("key", "value", null));
    }

    @Test
    void merge_NullValue_throwsNPE() {
        BiFunction<String, String, String> dummy = (v1, v2) -> v1;
        assertThrows(NullPointerException.class, () -> map.merge("key", null, dummy));
    }

    @Test
    void merge_KeyAbsent_InsertsValueAndReturnsIt() {
        String result = map.merge("k1", "v1", (vOld, vNew) -> fail("remapping should not be called"));
        assertEquals("v1", result);
        assertEquals("v1", map.get("k1"));
    }

    @Test
    void merge_KeyPresent_UsesRemappingFunction() {
        // First insertion
        map.merge("k2", "first", (vOld, vNew) -> fail("remapping should not be called on first insert"));
        // Second merge – combine the old and new values
        BiFunction<String, String, String> concat = (vOld, vNew) -> vOld + "+" + vNew;
        String result = map.merge("k2", "second", concat);
        assertEquals("first+second", result);
        assertEquals("first+second", map.get("k2"));
    }

    @Test
    void merge_RemappingFunctionReturnsNull_RemovesEntry() {
        // Insert an initial value
        map.merge("k3", "value", (vOld, vNew) -> fail("remapping should not be called on first insert"));
        // Remapping returns null → entry should be removed and merge should return null
        BiFunction<String, String, String> returnsNull = (vOld, vNew) -> null;
        String result = map.merge("k3", "ignored", returnsNull);
        assertNull(result);
        assertFalse(map.containsKey("k3"));
    }

    @Test
    void mergeWhenKeyAbsent_InsertsValueAndReturnsIt() {
        // key "alpha" is absent, value 10 should be stored and returned.
        Integer result = intMap.merge("alpha", 10, (oldV, newV) -> oldV + newV);
        assertEquals(10, result);
        assertEquals(10, intMap.get("alpha"));
    }

    @Test
    void mergeWhenKeyPresent_UsesRemappingFunction() {
        // pre‑populate the map with key "beta" → 4
        intMap.put("beta", 4);
        // merge with new value 5; remapping multiplies the two numbers.
        Integer result = intMap.merge("beta", 5, (oldV, newV) -> oldV * newV);
        assertEquals(20, result);
        assertEquals(20, intMap.get("beta"));
    }

    @Test
    void mergeRemappingReturnsNull_RemovesEntry() {
        intMap.put("gamma", 7);
        BiFunction<Integer, Integer, Integer> returnsNull = (oldV, newV) -> null;
        Integer result = intMap.merge("gamma", 7, returnsNull);
        assertNull(result);
        assertFalse(intMap.containsKey("gamma"));
    }

    @Test
    void mergeRemappingThrowsException_PropagatesAndLeavesMapUnchanged() {
        intMap.put("delta", 3);
        BiFunction<Integer, Integer, Integer> throwsException = (oldV, newV) -> {
            throw new IllegalStateException("boom");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> intMap.merge("delta", 3, throwsException));
        assertEquals("boom", ex.getMessage());
        // original value must still be present
        assertEquals(3, intMap.get("delta"));
    }

    @Test
    void mergeWithNullKeyAbsent_InsertsMaskedNullKey() {
        Integer result = intMap.merge(null, 42, (oldV, newV) -> oldV + newV);
        assertEquals(42, result);
        assertEquals(42, intMap.get(null));
    }

    @Test
    void mergeWithNullKeyPresent_UsesRemappingFunction() {
        // first insertion with null key
        intMap.merge(null, 42, (oldV, newV) -> oldV);
        // second merge: 42 (old) - 8 (new) = 34
        Integer result = intMap.merge(null, 8, (oldV, newV) -> oldV - newV);
        assertEquals(34, result);
        assertEquals(34, intMap.get(null));
    }

    @Test
    void mergeRemappingReturnsWrongType_ThrowsClassCastException() {
        intMap.put("theta", 2);
        BiFunction<Integer, Integer, String> wrongReturn = (oldV, newV) -> "string";
        // Cast to raw BiFunction to bypass compile‑time generic checking.
        assertThrows(ClassCastException.class, () -> intMap.merge("theta", 2, (BiFunction) wrongReturn));
    }

    @Test
    void mergeInternalMapThrowsException_PropagatesUnsupportedOperationException() {
        // Stub the mock to throw on any merge call.
        when(mockInternalMap.merge(any(), any(), any())).thenThrow(new UnsupportedOperationException("merge not supported"));
        // Use the mock inside a fresh map instance.
        IntegerMap mapWithMock = new IntegerMap(mockInternalMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> mapWithMock.merge("iota", 5, (oldV, newV) -> oldV + newV));
        assertEquals("merge not supported", ex.getMessage());
        // Verify that merge was indeed invoked on the mock.
        verify(mockInternalMap, times(1)).merge(any(), any(), any());
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void merge_NullArguments_ThrowNPE(String key, Integer value, BiFunction<Integer, Integer, Integer> remap, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> intMap.merge(key, value, remap));
    }
}
