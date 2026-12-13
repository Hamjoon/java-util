package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_replace_2_Test {

    private TestMap<String, String> map;

    /**
     * Simple concrete implementation that forwards to a {@link ConcurrentHashMap}.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Constructor used for injecting a mocked {@code internalMap}.
         */
        TestMap(ConcurrentMap<Object, Object> backing) {
            super(backing);
        }
    }

    /**
     * Subclass that throws a {@link NullPointerException} from {@code maskNullKey}.
     */
    private static class BadKeyMap extends AbstractConcurrentNullSafeMap<String, String> {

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

    /**
     * Subclass that throws a {@link NullPointerException} from {@code maskNullValue}.
     */
    private static class BadValueMap extends AbstractConcurrentNullSafeMap<String, String> {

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
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    /**
     * Supplies arguments for {@link #replaceNormalBehaviour(Object, Object, Object, Object)}.
     * Each tuple contains:
     * <ul>
     *   <li>key to replace</li>
     *   <li>new value</li>
     *   <li>expected return value from {@code replace}</li>
     *   <li>expected value stored in the map after the call (or {@code null} if absent)</li>
     * </ul>
     */
    private static Stream<Arguments> replaceNormalBehaviourProvider() {
        return Stream.of(// existing non‑null key
        Arguments.of("a", "new", "old", "new"), // non‑existent non‑null key
        Arguments.of("b", "new", null, null), // existing null key
        Arguments.of(null, "new", "old", "new"), // non‑existent null key
        Arguments.of(null, "new", null, null), // existing key -> null value
        Arguments.of("c", null, "old", null), // non‑existent key -> null value
        Arguments.of("d", null, null, null), // non‑existent null key -> null value
        Arguments.of(null, null, "old", null), // existing key whose current value is null, replace with non‑null
        Arguments.of("e", "new", null, "new"), // existing key whose current value is null, replace with null again
        Arguments.of("e", null, null, null), // replace with same value
        Arguments.of("f", "same", "same", "same"), // replace null value with null again
        Arguments.of("g", null, null, null), // replace on empty map
        Arguments.of("h", "any", null, null), // replace using a different String instance that is equal
        Arguments.of("i", "any", null, null), // String key that is distinct (previously Integer vs Long test)
        Arguments.of("1", "one", null, null));
    }

    @Test
    void replaceExistingKey_returnsOldValue_andUpdatesEntry() {
        // given
        map.put("key", "old");
        // when
        String returned = map.replace("key", "new");
        // then
        assertEquals("old", returned, "replace should return the previous value");
        assertEquals("new", map.get("key"), "map should contain the new value after replace");
    }

    @Test
    void replaceNonExistingKey_returnsNull_andLeavesMapUnchanged() {
        // given
        map.put("existing", "value");
        // when
        String returned = map.replace("missing", "new");
        // then
        assertNull(returned, "replace of a missing key should return null");
        assertNull(map.get("missing"), "missing key should still be absent");
        assertEquals("value", map.get("existing"), "other entries must remain unchanged");
    }

    @Test
    void replaceNullKey_handlesNullKeyCorrectly() {
        // given
        map.put(null, "oldNullKey");
        // when
        String returned = map.replace(null, "newNullKey");
        // then
        assertEquals("oldNullKey", returned, "replace should return the previous value for a null key");
        assertEquals("newNullKey", map.get(null), "null key should now map to the new value");
    }

    @Test
    void replaceKeyWithNullValue_updatesToNull() {
        // given
        map.put("k", "value");
        // when
        String returned = map.replace("k", null);
        // then
        assertEquals("value", returned, "replace should return the previous non‑null value");
        assertNull(map.get("k"), "value should now be null after replace");
    }

    @Test
    void replaceKeyHavingNullValue_returnsNull_andUpdates() {
        // given
        map.put("k", null);
        // when
        String returned = map.replace("k", "newValue");
        // then
        assertNull(returned, "replace should return null when the previous value was null");
        assertEquals("newValue", map.get("k"), "key should now map to the new non‑null value");
    }

    @ParameterizedTest(name = "[{index}] replace(key={0}, value={1}) ⇒ expected={2}")
    @MethodSource("replaceNormalBehaviourProvider")
    void replaceNormalBehaviour(Object key, Object value, Object expectedReturn, Object expectedStored) {
        // -------------------------------------------------
        // given – set up the initial map state according to the test description
        // -------------------------------------------------
        // Helper to put initial entries when they are required
        if ("a".equals(key))
            map.put("a", "old");
        if ("c".equals(key))
            map.put("c", "old");
        if (null == key && "old".equals(expectedReturn))
            map.put(null, "old");
        if ("e".equals(key))
            map.put("e", null);
        if ("f".equals(key))
            map.put("f", "same");
        if ("g".equals(key))
            map.put("g", null);
        // different String instance but equal
        if ("i".equals(key))
            map.put(new String("i"), "old");
        // distinct String key used instead of Long/Integer test
        if ("1".equals(key))
            map.put("1", "old");
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        String returned = (String) map.replace((String) key, (String) value);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        assertEquals(expectedReturn, returned, () -> "replace should return " + expectedReturn);
        assertEquals(expectedStored, map.get(key), () -> "after replace the stored value for key [" + key + "] should be " + expectedStored);
    }

    @Test
    void replacePropagates_NullPointerException_FromInternalMap() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new NullPointerException("boom"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        // when / then
        assertThrows(NullPointerException.class, () -> mapWithMock.replace("anyKey", "anyValue"), "NullPointerException should be propagated");
    }

    @Test
    void replacePropagates_UnsupportedOperationException_FromInternalMap() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new UnsupportedOperationException("unsupported"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> mapWithMock.replace("anyKey", "anyValue"), "UnsupportedOperationException should be propagated");
    }

    @Test
    void replacePropagates_ClassCastException_FromInternalMap() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new ClassCastException("bad cast"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        // when / then
        assertThrows(ClassCastException.class, () -> mapWithMock.replace("anyKey", "anyValue"), "ClassCastException should be propagated");
    }

    @Test
    void replacePropagates_IllegalArgumentException_FromInternalMap() {
        // given
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.replace(any(), any())).thenThrow(new IllegalArgumentException("illegal"));
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        // when / then
        assertThrows(IllegalArgumentException.class, () -> mapWithMock.replace("anyKey", "anyValue"), "IllegalArgumentException should be propagated");
    }

    @Test
    void replacePropagates_ClassCastException_FromUnmaskNullValue() {
        // given – a map whose internalMap returns an Integer, which cannot be cast to String
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        // Integer
        when(mockMap.replace(any(), any())).thenReturn(42);
        TestMap<String, String> mapWithMock = new TestMap<>(mockMap);
        // ensure key exists (not strictly needed)
        mapWithMock.put("key1", "old");
        // when / then
        assertThrows(ClassCastException.class, () -> mapWithMock.replace("key1", "newValue"), "ClassCastException from unmaskNullValue should be propagated");
    }

    @Test
    void replacePropagates_Exception_FromMaskNullKey() {
        BadKeyMap badKeyMap = new BadKeyMap();
        // normal entry
        badKeyMap.put("good", "value");
        assertThrows(NullPointerException.class, () -> badKeyMap.replace("BAD_KEY", "someValue"), "Exception thrown by maskNullKey must propagate");
    }

    @Test
    void replacePropagates_Exception_FromMaskNullValue() {
        BadValueMap badValueMap = new BadValueMap();
        badValueMap.put("goodKey", "oldValue");
        assertThrows(NullPointerException.class, () -> badValueMap.replace("goodKey", "BAD_VALUE"), "Exception thrown by maskNullValue must propagate");
    }
}
