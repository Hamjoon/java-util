package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.ConcurrentHashMap;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_2_Test {

    @Mock
    private ConcurrentMap<Object, Object> internalMapMock;

    private TestMap mapUnderTest;

    /**
     * a concrete subclass that makes the null‑masking behaviour predictable for the test
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        /**
         * simple identity masking – replace null with a recognizable sentinel
         */
        @Override
        protected Object maskNullKey(String key) {
            return key == null ? "<NULL_KEY>" : key;
        }

        @Override
        protected Object maskNullValue(String value) {
            return value == null ? "<NULL_VALUE>" : value;
        }

        // the other abstract members are not needed for these tests
        @Override
        public void clear() {
        }

        @Override
        public String compute(String key, java.util.function.BiFunction<? super String, ? super String, ? extends String> remappingFunction) {
            return null;
        }

        @Override
        public String computeIfAbsent(String key, java.util.function.Function<? super String, ? extends String> mappingFunction) {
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
        public java.util.Set<Entry<String, String>> entrySet() {
            return null;
        }

        @Override
        public String get(Object key) {
            return null;
        }

        @Override
        public String getOrDefault(Object key, String defaultValue) {
            return null;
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
        public String merge(String key, String value, java.util.function.BiFunction<? super String, ? super String, ? extends String> remappingFunction) {
            return null;
        }

        @Override
        public String put(String key, String value) {
            return null;
        }

        @Override
        public void putAll(java.util.Map<? extends String, ? extends String> m) {
        }

        @Override
        public String putIfAbsent(String key, String value) {
            return null;
        }

        @Override
        public String remove(Object key) {
            return null;
        }

        @Override
        public String replace(String key, String value) {
            return null;
        }

        @Override
        public boolean replace(String key, String oldValue, String newValue) {
            return false;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public java.util.Collection<String> values() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mapUnderTest = new TestMap(internalMapMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mock interactions for isolation
        reset(internalMapMock);
    }

    @Test
    void remove_nonNullKeyAndValue_delegatesToInternalMap() {
        // arrange
        when(internalMapMock.remove("myKey", "myValue")).thenReturn(true);
        // act
        boolean result = mapUnderTest.remove("myKey", "myValue");
        // assert
        assertTrue(result);
        verify(internalMapMock, times(1)).remove("myKey", "myValue");
    }

    @Test
    void remove_nullKey_delegatesWithMaskedKey() {
        // arrange
        when(internalMapMock.remove("<NULL_KEY>", "value")).thenReturn(false);
        // act
        boolean result = mapUnderTest.remove(null, "value");
        // assert
        assertFalse(result);
        verify(internalMapMock, times(1)).remove("<NULL_KEY>", "value");
    }

    @Test
    void remove_nullValue_delegatesWithMaskedValue() {
        // arrange
        when(internalMapMock.remove("key", "<NULL_VALUE>")).thenReturn(true);
        // act
        boolean result = mapUnderTest.remove("key", null);
        // assert
        assertTrue(result);
        verify(internalMapMock, times(1)).remove("key", "<NULL_VALUE>");
    }

    @Test
    void remove_nullKeyAndNullValue_delegatesWithBothMasked() {
        // arrange
        when(internalMapMock.remove("<NULL_KEY>", "<NULL_VALUE>")).thenReturn(false);
        // act
        boolean result = mapUnderTest.remove(null, null);
        // assert
        assertFalse(result);
        verify(internalMapMock, times(1)).remove("<NULL_KEY>", "<NULL_VALUE>");
    }

    @Test
    void remove_propagatesInternalMapReturnValue() {
        // arrange
        when(internalMapMock.remove("k1", "v1")).thenReturn(true);
        when(internalMapMock.remove("k2", "v2")).thenReturn(false);
        // act & assert
        assertTrue(mapUnderTest.remove("k1", "v1"));
        assertFalse(mapUnderTest.remove("k2", "v2"));
        verify(internalMapMock).remove("k1", "v1");
        verify(internalMapMock).remove("k2", "v2");
    }

    @Test
    void remove_matchingKeyAndValue_returnsTrue() {
        // map contains ("alpha" -> "beta")
        when(internalMapMock.remove("alpha", "beta")).thenReturn(true);
        assertTrue(mapUnderTest.remove("alpha", "beta"));
        verify(internalMapMock).remove("alpha", "beta");
    }

    @Test
    void remove_nonMatchingValue_returnsFalse() {
        // key exists but with a different value
        when(internalMapMock.remove("alpha", "different")).thenReturn(false);
        assertFalse(mapUnderTest.remove("alpha", "different"));
        verify(internalMapMock).remove("alpha", "different");
    }

    @Test
    void remove_absentKey_returnsFalse() {
        when(internalMapMock.remove("nonexistent", "any")).thenReturn(false);
        assertFalse(mapUnderTest.remove("nonexistent", "any"));
        verify(internalMapMock).remove("nonexistent", "any");
    }

    @Test
    void remove_nullKey_success() {
        // map contains (<NULL_KEY> -> "val")
        when(internalMapMock.remove("<NULL_KEY>", "val")).thenReturn(true);
        assertTrue(mapUnderTest.remove(null, "val"));
        verify(internalMapMock).remove("<NULL_KEY>", "val");
    }

    @Test
    void remove_nullValue_success() {
        // map contains ("key" -> <NULL_VALUE>)
        when(internalMapMock.remove("key", "<NULL_VALUE>")).thenReturn(true);
        assertTrue(mapUnderTest.remove("key", null));
        verify(internalMapMock).remove("key", "<NULL_VALUE>");
    }

    @Test
    void remove_nullKeyAndNullValue_success() {
        // map contains (<NULL_KEY> -> <NULL_VALUE>)
        when(internalMapMock.remove("<NULL_KEY>", "<NULL_VALUE>")).thenReturn(true);
        assertTrue(mapUnderTest.remove(null, null));
        verify(internalMapMock).remove("<NULL_KEY>", "<NULL_VALUE>");
    }

    @Test
    void remove_invalidKeyType_throwsClassCastException() {
        // key is Integer while map expects String
        assertThrows(ClassCastException.class, () -> mapUnderTest.remove(12345, "val"));
    }

    @Test
    void remove_invalidValueType_throwsClassCastException() {
        // value is Boolean while map expects String
        assertThrows(ClassCastException.class, () -> mapUnderTest.remove("key", true));
    }

    @Test
    void remove_nullKeyMismatchedValue_returnsFalse() {
        // map contains (<NULL_KEY> -> "val")
        when(internalMapMock.remove("<NULL_KEY>", "different")).thenReturn(false);
        assertFalse(mapUnderTest.remove(null, "different"));
        verify(internalMapMock).remove("<NULL_KEY>", "different");
    }

    @Test
    void remove_existingKeyMismatchedNullValue_returnsFalse() {
        // map contains ("keyWithNull" -> "val")
        when(internalMapMock.remove("keyWithNull", "<NULL_VALUE>")).thenReturn(false);
        assertFalse(mapUnderTest.remove("keyWithNull", null));
        verify(internalMapMock).remove("keyWithNull", "<NULL_VALUE>");
    }

    @Test
    void remove_matchingValueDifferentInstance_returnsTrue() {
        // new String("beta") is equal to "beta"
        when(internalMapMock.remove("alpha", "beta")).thenReturn(true);
        assertTrue(mapUnderTest.remove("alpha", new String("beta")));
        verify(internalMapMock).remove("alpha", "beta");
    }

    @Test
    void remove_multipleEntries_successAndSizeReduced() {
        // Use a real ConcurrentHashMap to verify actual state changes.
        ConcurrentMap<Object, Object> realInternal = new ConcurrentHashMap<>();
        // Populate three entries (no nulls, so masking is identity)
        realInternal.put("first", "value1");
        realInternal.put("second", "value2");
        realInternal.put("third", "value3");
        TestMap realMap = new TestMap(realInternal);
        // Removal should succeed
        assertTrue(realMap.remove("second", "value2"));
        // Verify the entry is gone and size is now 2
        assertEquals(2, realInternal.size());
        assertFalse(realInternal.containsKey("second"));
        assertTrue(realInternal.containsKey("first"));
        assertTrue(realInternal.containsKey("third"));
    }

    @Test
    void remove_onEmptyMap_nullKeyNullValue_returnsFalse() {
        // Empty real internal map
        ConcurrentMap<Object, Object> emptyInternal = new ConcurrentHashMap<>();
        TestMap emptyMap = new TestMap(emptyInternal);
        assertFalse(emptyMap.remove(null, null));
        assertTrue(emptyInternal.isEmpty());
    }

    @Test
    void remove_internalMapNull_throwsNullPointerException() {
        TestMap mapWithNullInternal = new TestMap(null);
        assertThrows(NullPointerException.class, () -> mapWithNullInternal.remove("anyKey", "anyValue"));
    }

    @Test
    void remove_internalMapThrowsUnsupportedOperationException_propagates() {
        // Configure mock to throw on remove
        doThrow(new UnsupportedOperationException("remove not supported")).when(internalMapMock).remove("key", "value");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> mapUnderTest.remove("key", "value"));
        assertEquals("remove not supported", ex.getMessage());
        verify(internalMapMock).remove("key", "value");
    }
}