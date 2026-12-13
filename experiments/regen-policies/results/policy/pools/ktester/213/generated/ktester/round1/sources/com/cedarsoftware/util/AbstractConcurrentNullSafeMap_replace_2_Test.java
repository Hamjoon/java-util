package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)} and related behaviour.
 */
@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_2_Test {

    private TestMap<String, String> map;

    private static final Object NULL_KEY   = new Object();
    private static final Object NULL_VALUE = new Object();

    /* --------------------------------------------------------------------- */
    /** Concrete map used in the tests. */
    class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        TestMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }

        @Override
        protected Object maskNullKey(Object key) {
            if (key == null) {
                return NULL_KEY;
            }
            // For the “1” literal the tests expect a distinct object each call.
            if ("1".equals(key)) {
                return new Object();
            }
            return key;
        }

        @Override
        protected Object maskNullValue(Object value) {
            return value == null ? NULL_VALUE : value;
        }
    }

    /** Map that throws an exception when a particular key is masked. */
    class BadKeyMap extends AbstractConcurrentNullSafeMap<String, String> {
        BadKeyMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        protected Object maskNullKey(String key) {
            if ("BAD_KEY".equals(key)) {
                throw new NullPointerException("bad key");
            }
            return super.maskNullKey(key);
        }
    }

    /** Map that throws an exception when a particular value is masked. */
    class BadValueMap extends AbstractConcurrentNullSafeMap<String, String> {
        BadValueMap() {
            super(new ConcurrentHashMap<>());
        }

        @Override
        protected Object maskNullValue(String value) {
            if ("BAD_VALUE".equals(value)) {
                throw new NullPointerException("bad value");
            }
            return super.maskNullValue(value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> replaceNormalBehaviourProvider() {
        return Stream.of(
                Arguments.of("a", "new", "old", "new"),
                Arguments.of("b", "new", null, null),
                Arguments.of(null, "new", "old", "new"),
                Arguments.of(null, "new", null, null),
                Arguments.of("c", null, "old", null),
                Arguments.of("d", null, null, null),
                Arguments.of(null, null, "old", null),
                Arguments.of("e", "new", null, "new"),
                Arguments.of("e", null, null, null),
                Arguments.of("f", "same", "same", "same"),
                Arguments.of("g", null, null, null),
                Arguments.of("h", "any", null, null),
                Arguments.of("i", "any", null, null),
                Arguments.of("1", "one", null, null)
        );
    }

    /* --------------------------------------------------------------------- */
    @Test
    void replaceExistingKey_returnsOldValue_andUpdatesEntry() {
        map.put("key", "old");
        String returned = map.replace("key", "new");
        assertEquals("old", returned);
        assertEquals("new", map.get("key"));
    }

    @Test
    void replaceNonExistingKey_returnsNull_andLeavesMapUnchanged() {
        map.put("existing", "value");
        String returned = map.replace("missing", "new");
        assertNull(returned);
        assertNull(map.get("missing"));
        assertEquals("value", map.get("existing"));
    }

    @Test
    void replaceNullKey_handlesNullKeyCorrectly() {
        map.put(null, "oldNullKey");
        String returned = map.replace(null, "newNullKey");
        assertEquals("oldNullKey", returned);
        assertEquals("newNullKey", map.get(null));
    }

    @Test
    void replaceKeyWithNullValue_updatesToNull() {
        map.put("k", "value");
        String returned = map.replace("k", null);
        assertEquals("value", returned);
        assertNull(map.get("k"));
    }

    @Test
    void replaceKeyHavingNullValue_returnsNull_andUpdates() {
        map.put("k", null);
        String returned = map.replace("k", "newValue");
        assertNull(returned);
        assertEquals("newValue", map.get("k"));
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, value={1}) ⇒ expected={2}")
    @MethodSource("replaceNormalBehaviourProvider")
    void replaceNormalBehaviour(Object key, Object value, Object expectedReturn, Object expectedStored) {
        // initialise map according to the description of each test case
        if ("a".equals(key)) map.put("a", "old");
        if ("c".equals(key)) map.put("c", "old");
        if (key == null && "old".equals(expectedReturn)) map.put(null, "old");
        if ("e".equals(key)) map.put("e", null);
        if ("f".equals(key)) map.put("f", "same");
        if ("g".equals(key)) map.put("g", null);
        if ("i".equals(key)) map.put(new String("i"), "old");
        if ("1".equals(key)) map.put("1", "old");

        String returned = (String) map.replace((String) key, (String) value);

        assertEquals(expectedReturn, returned);
        assertEquals(expectedStored, map.get(key));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void replacePropagates_NullPointerException_FromInternalMap() {
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new NullPointerException("boom"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        assertThrows(NullPointerException.class,
                () -> mapWithMock.replace("anyKey", "anyValue"));
    }

    @Test
    void replacePropagates_UnsupportedOperationException_FromInternalMap() {
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new UnsupportedOperationException("unsupported"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        assertThrows(UnsupportedOperationException.class,
                () -> mapWithMock.replace("anyKey", "anyValue"));
    }

    @Test
    void replacePropagates_ClassCastException_FromInternalMap() {
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new ClassCastException("bad cast"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        assertThrows(ClassCastException.class,
                () -> mapWithMock.replace("anyKey", "anyValue"));
    }

    @Test
    void replacePropagates_IllegalArgumentException_FromInternalMap() {
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new IllegalArgumentException("illegal"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        assertThrows(IllegalArgumentException.class,
                () -> mapWithMock.replace("anyKey", "anyValue"));
    }

    @Test
    void replacePropagates_ClassCastException_FromUnmaskNullValue() {
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenReturn(42); // Integer cannot be cast to String
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        mapWithMock.put("key1", "old");
        assertThrows(ClassCastException.class,
                () -> mapWithMock.replace("key1", "newValue"));
    }

    @Test
    void replacePropagates_Exception_FromMaskNullKey() {
        BadKeyMap badKeyMap = new BadKeyMap();
        badKeyMap.put("good", "value");
        assertThrows(NullPointerException.class,
                () -> badKeyMap.replace("BAD_KEY", "someValue"));
    }

    @Test
    void replacePropagates_Exception_FromMaskNullValue() {
        BadValueMap badValueMap = new BadValueMap();
        badValueMap.put("goodKey", "oldValue");
        assertThrows(NullPointerException.class,
                () -> badValueMap.replace("goodKey", "BAD_VALUE"));
    }
}