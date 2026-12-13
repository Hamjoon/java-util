package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// allow non‑static @MethodSource
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AbstractConcurrentNullSafeMap_isEmpty_Test {

    private TestMap mapUnderTest;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Functional interface to allow lambda setup code that can throw.
     */
    @FunctionalInterface
    private interface Executable {

        void execute() throws Throwable;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store for most tests.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        mapUnderTest = new TestMap(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure each test gets a fresh instance.
        mapUnderTest = null;
    }

//     private static Stream<BasicScenario> basicScenariosProvider() {
//         return Stream.of(// map is already empty in setup
//         Arguments.of("new map", (Executable) () -> {
//         }, true), Arguments.of("single non‑null entry", (Executable) () -> {
//             mapUnderTest.put("k", "v");
//         }, false), Arguments.of("insert then remove", (Executable) () -> {
//             mapUnderTest.put("k", "v");
//             mapUnderTest.remove("k");
//         }, true), Arguments.of("clear after entries", (Executable) () -> {
//             mapUnderTest.put("a", "1");
//             mapUnderTest.put("b", "2");
//             mapUnderTest.clear();
//         }, true), Arguments.of("null key and null value", (Executable) () -> {
//             mapUnderTest.put(null, null);
//         }, false), Arguments.of("remove previously stored null key/value", (Executable) () -> {
//             mapUnderTest.put(null, null);
//             mapUnderTest.remove(null);
//         }, true));
//     }

    @Test
    void isEmpty_whenBackingMapIsEmpty_returnsTrue() {
        // GIVEN: a freshly created map (empty)
        // WHEN
        boolean result = mapUnderTest.isEmpty();
        // THEN
        assertTrue(result, "isEmpty() should return true for an empty map");
    }

    @Test
    void isEmpty_whenBackingMapHasNonNullEntry_returnsFalse() {
        // GIVEN
        mapUnderTest.put("key", "value");
        // WHEN
        boolean result = mapUnderTest.isEmpty();
        // THEN
        assertFalse(result, "isEmpty() should return false when the map contains entries");
    }

    @Test
    void isEmpty_whenBackingMapHasNullKey_returnsFalse() {
        // GIVEN
        mapUnderTest.put(null, "nullKey");
        // WHEN
        boolean result = mapUnderTest.isEmpty();
        // THEN
        assertFalse(result, "isEmpty() should return false when a null key is stored");
    }

    @Test
    void isEmpty_whenBackingMapHasNullValue_returnsFalse() {
        // GIVEN
        mapUnderTest.put("key", null);
        // WHEN
        boolean result = mapUnderTest.isEmpty();
        // THEN
        assertFalse(result, "isEmpty() should return false when a null value is stored");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("basicScenariosProvider")
    void isEmpty_basicScenarios(String description, Executable setup, boolean expected) throws Throwable {
        // GIVEN
        setup.execute();
        // WHEN
        boolean actual = mapUnderTest.isEmpty();
        // THEN
        assertEquals(expected, actual, () -> "Scenario '" + description + "' expected isEmpty() to be " + expected);
    }

    @Test
    void isEmpty_afterPutAll_returnsFalse() {
        // GIVEN
        Map<String, String> many = Map.of("a", "1", "b", "2", "c", "3");
        mapUnderTest.putAll(many);
        // WHEN
        boolean result = mapUnderTest.isEmpty();
        // THEN
        assertFalse(result, "isEmpty() should be false after putAll with entries");
    }

    @Test
    void isEmpty_afterReplaceOnEmpty_returnsTrue() {
        // GIVEN: map is empty (setup from @BeforeEach)
        // WHEN: replace on a non‑existent key (should not add anything)
        mapUnderTest.replace("missing", "value");
        // THEN
        assertTrue(mapUnderTest.isEmpty(), "isEmpty() must stay true when replace() is invoked on an empty map");
    }

    @Test
    void isEmpty_whenInternalMapIsNull_throwsNullPointerException() throws Exception {
        // GIVEN: force the internalMap field to null via reflection
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(mapUnderTest, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> mapUnderTest.isEmpty(), "Calling isEmpty() with a null internalMap should throw NPE");
    }

    @Test
    void isEmpty_whenUnderlyingMapThrowsUnsupportedOperationException_propagates() {
        // GIVEN: a mock ConcurrentMap that throws on isEmpty()
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
        TestMap faultyMap = new TestMap(mockMap);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, faultyMap::isEmpty, "isEmpty() must propagate UnsupportedOperationException from the backing map");
    }
}