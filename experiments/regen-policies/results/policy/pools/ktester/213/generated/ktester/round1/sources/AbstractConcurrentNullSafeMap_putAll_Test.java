package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putAll_Test {

    private TestMap map;

    private ConcurrentMap<Object, Object> internalMap;

    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        internalMap = new ConcurrentHashMap<>();
        map = new TestMap(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        internalMap.clear();
    }

    private static Stream<Arguments> putAllScenarios() {
        return Stream.of(Arguments.of(emptyMap(), 0, emptyMap()), Arguments.of(mapOf("a", 1, "b", 2), 2, mapOf("a", 1, "b", 2)), Arguments.of(mapOf(null, 10, "c", 20), 2, mapOf(null, 10, "c", 20)), Arguments.of(mapOf("x", null, "y", 30), 2, mapOf("x", null, "y", 30)), Arguments.of(mapOf(null, null), 1, mapOf(null, null)), Arguments.of(duplicateKeyMap(), 1, mapOf("dup", 2)), Arguments.of(mapOf("k1", 100), 1, mapOf("k1", 100)));
    }

    private static Map<String, Integer> emptyMap() {
        return new HashMap<>();
    }

    private static Map<String, Integer> mapOf(Object... kv) {
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            @SuppressWarnings("unchecked")
            String key = (String) kv[i];
            @SuppressWarnings("unchecked")
            Integer value = (Integer) kv[i + 1];
            m.put(key, value);
        }
        return m;
    }

    private static Map<String, Integer> duplicateKeyMap() {
        Map<String, Integer> m = new HashMap<>();
        m.put("dup", 1);
        m.put("dup", 2);
        return m;
    }

    @Test
    void putAllCopiesAllEntriesIncludingNulls() {
        Map<String, Integer> source = new HashMap<>();
        source.put("key1", 1);
        source.put(null, 2);
        source.put("key2", null);
        map.putAll(source);
        assertEquals(3, map.size(), "Map should contain three entries");
        assertEquals(1, map.get("key1"));
        assertEquals(2, map.get(null));
        assertNull(map.get("key2"));
    }

    @Test
    void putAllDelegatesToInternalMapPut() {
        ConcurrentMap<Object, Object> spyInternal = org.mockito.Mockito.spy(new ConcurrentHashMap<>());
        TestMap spyMap = new TestMap(spyInternal);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 10);
        source.put(null, 20);
        source.put("b", null);
        spyMap.putAll(source);
        org.mockito.Mockito.verify(spyInternal, org.mockito.Mockito.times(3)).put(org.mockito.Mockito.any(), org.mockito.Mockito.any());
        assertEquals(10, spyMap.get("a"));
        assertEquals(20, spyMap.get(null));
        assertNull(spyMap.get("b"));
    }

    @ParameterizedTest(name = "[{index}] putAll with source={0}")
    @MethodSource("putAllScenarios")
    void putAllParameterizedTest(Map<String, Integer> source, int expectedSize, Map<String, Integer> expectedVisible) {
        if (source.containsKey("k1") && expectedVisible.get("k1") == 100) {
            map.put("k1", 42);
        }
        map.putAll(source);
        assertEquals(expectedSize, map.size(), () -> "Expected size " + expectedSize + " after putAll");
        // Verify each expected entry is present with the correct value (including nulls)
        for (Map.Entry<String, Integer> entry : expectedVisible.entrySet()) {
            assertEquals(entry.getValue(), map.get(entry.getKey()), "Value mismatch for key: " + entry.getKey());
        }
    }

    @Test
    void putAllWithNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> map.putAll(null), "putAll(null) should throw NullPointerException");
    }

    @Test
    void putAllOverwritesExistingKey() {
        map.put("existing", 1);
        assertEquals(1, map.get("existing"));
        Map<String, Integer> source = mapOf("existing", 99);
        map.putAll(source);
        assertEquals(99, map.get("existing"));
        assertEquals(1, map.size(), "Map size should remain 1 after overwrite");
    }

    @Test
    void internalMapReceivesMaskedObjectsForNulls() throws Exception {
        Map<String, Integer> source = mapOf(null, null);
        map.putAll(source);
        assertEquals(1, internalMap.size(), "Internal map should contain one entry");
        Map.Entry<Object, Object> entry = internalMap.entrySet().iterator().next();
        java.lang.reflect.Method maskKey = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
        java.lang.reflect.Method maskValue = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullValue", Object.class);
        maskKey.setAccessible(true);
        maskValue.setAccessible(true);
        Object expectedMaskedKey = maskKey.invoke(map, (Object) null);
        Object expectedMaskedValue = maskValue.invoke(map, (Object) null);
        assertSame(expectedMaskedKey, entry.getKey(), "Internal map should store masked null key");
        assertSame(expectedMaskedValue, entry.getValue(), "Internal map should store masked null value");
    }
}
