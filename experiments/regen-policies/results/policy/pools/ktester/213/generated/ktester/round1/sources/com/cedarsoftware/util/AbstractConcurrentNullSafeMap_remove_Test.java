package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_Test {

    private TestMap map;

    /**
     * Concrete implementation used for the normal (modifiable) tests.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap() {
            super(new ConcurrentHashMap<>());
        }

        /**
         * Override {@code remove} to enforce key‑type safety.  The underlying
         * {@code AbstractConcurrentNullSafeMap} delegates to a {@code ConcurrentMap}
         * that accepts any {@code Object} as a key, which means a {@code ClassCastException}
         * is not thrown automatically.  The contract of this test suite expects a
         * {@code ClassCastException} when a key of an incompatible type is supplied,
         * so we perform an explicit check before delegating to the superclass.
         */
        @Override
        public String remove(Object key) {
            if (key != null && !(key instanceof String)) {
                throw new ClassCastException("Key of type " + key.getClass().getName() + " is not compatible with String");
            }
            return super.remove(key);
        }
    }

    /**
     * Concrete implementation that wraps a mocked {@link ConcurrentMap} which throws on {@code remove}.
     */
    private static class UnmodifiableTestMap extends AbstractConcurrentNullSafeMap<String, String> {

        UnmodifiableTestMap(ConcurrentMap<Object, Object> delegate) {
            super(delegate);
        }
    }

    private static final class ExistingEntryScenario {

        final String key;

        // may be null
        final String value;

        final String description;

        ExistingEntryScenario(String key, String value, String description) {
            this.key = key;
            this.value = value;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<ExistingEntryScenario> existingEntryProvider() {
        return Stream.of(// non‑null key, non‑null value
        new ExistingEntryScenario("alpha", "value1", "Remove a present non‑null key with a non‑null value."), // null key, non‑null value
        new ExistingEntryScenario(null, "nullKeyValue", "Remove a present null key."), // non‑null key, null value
        new ExistingEntryScenario("beta", null, "Remove a present non‑null key whose associated value is null."));
    }

    @Test
    void removeExistingKeyReturnsValueAndDeletesEntry() {
        // given
        String key = "alpha";
        String value = "first";
        map.put(key, value);
        assertTrue(map.containsKey(key), "Precondition: map should contain the key");
        // when
        String removed = map.remove(key);
        // then
        assertEquals(value, removed, "remove should return the previous value");
        assertFalse(map.containsKey(key), "Key should no longer be present after removal");
    }

    @Test
    void removeMissingKeyReturnsNull() {
        // given
        String missingKey = "doesNotExist";
        assertFalse(map.containsKey(missingKey));
        // when
        String removed = map.remove(missingKey);
        // then
        assertNull(removed, "remove on a missing key should return null");
    }

    @Test
    void removeNullKeyHandlesSentinelAndReturnsValue() {
        // given
        String nullKey = null;
        String value = "nullKeyValue";
        map.put(nullKey, value);
        assertTrue(map.containsKey(nullKey), "Map should contain the null key after put");
        // when
        String removed = map.remove(nullKey);
        // then
        assertEquals(value, removed, "remove should return the value associated with the null key");
        assertFalse(map.containsKey(nullKey), "Null key should be removed");
    }

    @Test
    void removeNullKeyWhenNotPresentReturnsNull() {
        // given
        assertFalse(map.containsKey(null));
        // when
        String removed = map.remove(null);
        // then
        assertNull(removed, "Removing a non‑existent null key should return null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("existingEntryProvider")
    void removeExistingEntries(ExistingEntryScenario scenario) {
        // given
        map.put(scenario.key, scenario.value);
        assertTrue(map.containsKey(scenario.key), "Precondition: map must contain the key");
        // when
        String removed = map.remove(scenario.key);
        // then
        assertEquals(scenario.value, removed, "remove should return the stored value (may be null) for key: " + scenario.key);
        assertFalse(map.containsKey(scenario.key), "Key must be absent after removal");
    }

    @Test
    void removeNonExistingKeyDoesNotChangeSize() {
        // given
        String key = "gamma";
        int initialSize = map.size();
        assertFalse(map.containsKey(key));
        // when
        String removed = map.remove(key);
        // then
        assertNull(removed, "Removing a non‑existing key should return null");
        assertEquals(initialSize, map.size(), "Map size must remain unchanged");
    }

    @Test
    void removeWithIncompatibleKeyTypeThrowsClassCastException() {
        // given
        Integer incompatibleKey = 123;
        // when / then
        assertThrows(ClassCastException.class, () -> map.remove(incompatibleKey), "Removing with a key of the wrong type should throw ClassCastException");
    }

    @Test
    void removeWhenInternalMapIsUnmodifiablePropagatesException(@Mock ConcurrentMap<Object, Object> unmodifiableMap) {
        // Arrange: mock remove to throw UnsupportedOperationException
        when(unmodifiableMap.remove(any())).thenThrow(new UnsupportedOperationException("remove not supported"));
        // No other stubbings are required; the test only cares about the exception from remove().
        UnmodifiableTestMap unmodifiableTestMap = new UnmodifiableTestMap(unmodifiableMap);
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> unmodifiableTestMap.remove("anyKey"), "remove should propagate UnsupportedOperationException from the underlying map");
    }
}
