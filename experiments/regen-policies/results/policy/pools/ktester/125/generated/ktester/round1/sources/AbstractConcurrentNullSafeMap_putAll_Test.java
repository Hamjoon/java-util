package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putAll_Test {

    /**
     * Mock backing map used by the concrete test subclass.
     */
    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    /**
     * Instance of a concrete implementation of the abstract class under test.
     */
    private TestConcurrentNullSafeMap<String, String> mapUnderTest;

    /**
     * Simple concrete subclass that simply forwards the constructor argument to the abstract class.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test so that interactions are isolated.
        mapUnderTest = new TestConcurrentNullSafeMap<>(internalMapMock);
        // Ensure the mock is clean before each test.
        reset(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions remain on the mock.
        verifyNoMoreInteractions(internalMapMock);
    }

    /* ---------------------------------------------------------------------- */
    private static Stream<Arguments> nonNullEntryProvider() {
        return Stream.of(Arguments.of(Map.of("A", 1), "A", 1, "single entry"), Arguments.of(new LinkedHashMap<String, Integer>() {

            {
                put("X", 10);
                put("Y", 20);
                put("Z", 30);
            }
        }, "X", 10, "multiple entries"));
    }

    @Test
    void putAll_WithOnlyNonNullEntries_DelegatesToInternalMap() {
        // GIVEN a source map with only non‑null keys and values
        Map<String, String> source = new HashMap<>();
        source.put("first", "1");
        source.put("second", "2");
        // WHEN putAll is invoked
        mapUnderTest.putAll(source);
        // THEN the internal map receives exactly the same key/value pairs
        verify(internalMapMock).put("first", "1");
        verify(internalMapMock).put("second", "2");
    }

    @Test
    void putAll_WithNullKeyAndValue_UsesMaskedObjects() {
        // GIVEN a source map containing null keys and/or null values
        Map<String, String> source = new HashMap<>();
        // null key
        source.put(null, "valueForNullKey");
        // null value
        source.put("keyForNullValue", null);
        // both null (this overwrites the previous null‑key entry)
        source.put(null, null);
        // WHEN putAll is invoked
        mapUnderTest.putAll(source);
        // THEN internalMap.put is called twice with non‑null (masked) objects.
        // Capture the arguments to assert they are not the original nulls.
        ArgumentCaptor<Object> keyCaptor = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(internalMapMock, times(2)).put(keyCaptor.capture(), valueCaptor.capture());
        // Verify that none of the captured keys or values are null (they should be sentinel objects).
        for (Object capturedKey : keyCaptor.getAllValues()) {
            assertNotNull(capturedKey, "Masked key should never be null");
        }
        for (Object capturedValue : valueCaptor.getAllValues()) {
            assertNotNull(capturedValue, "Masked value should never be null");
        }
    }

    /* ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <K> Object maskKey(AbstractConcurrentNullSafeMap<K, ?> map, K key) {
        try {
            Method m = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullKey", Object.class);
            m.setAccessible(true);
            return m.invoke(map, key);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <V> Object maskValue(AbstractConcurrentNullSafeMap<?, V> map, V value) {
        try {
            Method m = AbstractConcurrentNullSafeMap.class.getDeclaredMethod("maskNullValue", Object.class);
            m.setAccessible(true);
            return m.invoke(map, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void putAll_EmptySourceMap_NoInteractions() {
        mapUnderTest.putAll(Collections.emptyMap());
        // No puts should happen
        verifyNoInteractions(internalMapMock);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void putAll_NullSourceMap_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> mapUnderTest.putAll(null));
    }
}
