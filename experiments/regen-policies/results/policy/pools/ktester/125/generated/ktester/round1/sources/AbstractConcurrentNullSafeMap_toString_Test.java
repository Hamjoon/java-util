package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_toString_Test {

    private AbstractConcurrentNullSafeMap<String, String> map;

    /**
     * Concrete implementation used only for testing the abstract class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }
    }

    /**
     * Simple POJO whose {@code toString()} returns the supplied name.
     */
    private static final class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        map = new TestMap(backing);
        // Populate the map with a mixture of normal, null‑key and null‑value entries.
        map.put(null, "nullKey");
        map.put("key", null);
        map.put("a", "b");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests to avoid cross‑test contamination.
        map.clear();
    }

    /**
     * Provides test data for the normal representation cases.
     *
     * Each {@code Arguments} consists of:
     * <ul>
     *   <li>a description (used only for readability)</li>
     *   <li>a {@code Consumer<AbstractConcurrentNullSafeMap<String,String>>} that populates the map</li>
     *   <li>the string that the mocked {@code MapUtilities.mapToString(..)} should return</li>
     * </ul>
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> representationCases() {
        return Stream.of(// Empty map
        org.junit.jupiter.params.provider.Arguments.of("Empty map", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> m.clear(), "{}"), // Single non‑null entry
        org.junit.jupiter.params.provider.Arguments.of("Single non‑null entry", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("foo", "bar");
        }, "{foo=bar}"), // Multiple non‑null entries (iteration order of ConcurrentHashMap is unspecified,
        // but for the purpose of this test we control the expected string via the mock)
        org.junit.jupiter.params.provider.Arguments.of("Multiple non‑null entries", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("a", "1");
            m.put("b", "2");
            m.put("c", "3");
        }, "{a=1, b=2, c=3}"), // Null key handling
        org.junit.jupiter.params.provider.Arguments.of("Null key handling", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put(null, "val");
        }, "{null=val}"), // Null value handling
        org.junit.jupiter.params.provider.Arguments.of("Null value handling", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("key", null);
        }, "{key=null}"), // Both key and value null
        org.junit.jupiter.params.provider.Arguments.of("Both key and value null", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put(null, null);
        }, "{null=null}"), // Mixed null and non‑null entries
        org.junit.jupiter.params.provider.Arguments.of("Mixed null and non‑null entries", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put(null, "first");
            m.put("second", null);
            m.put("third", "3");
        }, "{null=first, second=null, third=3}"), // Special characters in keys and values
        org.junit.jupiter.params.provider.Arguments.of("Special characters in keys and values", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("key,with,commas", "val=equals");
        }, "{key,with,commas=val=equals}"), // Custom object entries
        org.junit.jupiter.params.provider.Arguments.of("Custom object entries", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put(new Person("Alice").toString(), new Person("Bob").toString());
        }, "{Alice=Bob}"), // Large map representation (we only assert start/end and comma count)
        org.junit.jupiter.params.provider.Arguments.of("Large map representation", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            for (int i = 0; i < 100; i++) {
                m.put("k" + i, "v" + i);
            }
        }, "LARGE_MAP"), // Map after removal of an entry
        org.junit.jupiter.params.provider.Arguments.of("Map after removal of an entry", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("a", "1");
            m.put("b", "2");
            m.put("c", "3");
            m.remove("b");
        }, "{a=1, c=3}"), // Map after putIfAbsent with existing key
        org.junit.jupiter.params.provider.Arguments.of("Map after putIfAbsent with existing key", (Consumer<AbstractConcurrentNullSafeMap<String, String>>) m -> {
            m.clear();
            m.put("x", "10");
            m.putIfAbsent("x", "99");
        }, "{x=10}"));
    }

    @Test
    void toString_delegatesToMapUtilities_andReturnsItsResult() {
        // Arrange – mock the static utility method that actually builds the string.
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            String expected = "mockedStringRepresentation";
            mocked.when(() -> MapUtilities.mapToString(map)).thenReturn(expected);
            // Act – invoke the method under test.
            String actual = map.toString();
            // Assert – verify delegation and result.
            assertEquals(expected, actual, "toString should return the value supplied by MapUtilities.mapToString");
            mocked.verify(() -> MapUtilities.mapToString(map), times(1));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("representationCases")
    void toString_delegatesAndReturnsExpectedRepresentation(String description, Consumer<AbstractConcurrentNullSafeMap<String, String>> mapSetup, String expectedRepresentation) {
        // Arrange – prepare the map according to the scenario
        mapSetup.accept(map);
        // Mock static utility – for the "large map" case we generate the expected string dynamically
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            String toReturn = expectedRepresentation;
            if ("LARGE_MAP".equals(expectedRepresentation)) {
                // Build the expected string: {k0=v0, k1=v1, ..., k99=v99}
                StringBuilder sb = new StringBuilder("{");
                for (int i = 0; i < 100; i++) {
                    sb.append("k").append(i).append("=v").append(i);
                    if (i < 99)
                        sb.append(", ");
                }
                sb.append('}');
                toReturn = sb.toString();
            }
            mocked.when(() -> MapUtilities.mapToString(map)).thenReturn(toReturn);
            // Act
            String actual = map.toString();
            // Assert – the result must match the mocked value
            assertEquals(toReturn, actual, () -> "toString() should return the string supplied by MapUtilities.mapToString for case: " + description);
            mocked.verify(() -> MapUtilities.mapToString(map), times(1));
        }
        // Additional sanity checks for the large‑map case (comma count)
        if ("LARGE_MAP".equals(expectedRepresentation)) {
            // this will invoke the mock again
            String result = map.toString();
            assertTrue(result.startsWith("{") && result.endsWith("}"), "Large map representation must start with '{' and end with '}'");
            long commaCount = result.chars().filter(ch -> ch == ',').count();
            assertEquals(99, commaCount, "Large map representation must contain exactly 99 commas for 100 entries");
        }
    }

    @Test
    void toString_nullInternalMap_throwsNullPointerException() {
        // A subclass that passes null as the backing map.
        AbstractConcurrentNullSafeMap<String, String> nullBackedMap = new AbstractConcurrentNullSafeMap<String, String>(null) {
        };
        // No mocking – we expect the real static call to throw NPE because the map argument is null.
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            // Simulate the utility throwing NPE for a null internal map.
            mocked.when(() -> MapUtilities.mapToString(nullBackedMap)).thenThrow(new NullPointerException("internal map is null"));
            assertThrows(NullPointerException.class, nullBackedMap::toString, "Calling toString() when the internal map is null must throw NullPointerException");
        }
    }

    @Test
    void toString_keyToStringThrows_propagatesRuntimeException() {
        // Key object whose toString() throws.
        Object badKey = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("key failure");
            }
        };
        map.clear();
        // Use raw map reference to bypass generic type checking.
        ((AbstractConcurrentNullSafeMap) map).put(badKey, "value");
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            mocked.when(() -> MapUtilities.mapToString(map)).thenAnswer(invocation -> {
                // Simulate the utility iterating over the map and calling key.toString()
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    // will throw
                    e.getKey().toString();
                }
                return "";
            });
            RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "Exception from a key's toString() must propagate");
            assertEquals("key failure", ex.getMessage());
        }
    }

    @Test
    void toString_valueToStringThrows_propagatesRuntimeException() {
        // Value object whose toString() throws.
        Object badValue = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("value failure");
            }
        };
        map.clear();
        // Use raw map reference to bypass generic type checking.
        ((AbstractConcurrentNullSafeMap) map).put("key", badValue);
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            mocked.when(() -> MapUtilities.mapToString(map)).thenAnswer(invocation -> {
                for (Map.Entry<?, ?> e : map.entrySet()) {
                    // will throw
                    e.getValue().toString();
                }
                return "";
            });
            RuntimeException ex = assertThrows(RuntimeException.class, map::toString, "Exception from a value's toString() must propagate");
            assertEquals("value failure", ex.getMessage());
        }
    }

    @Test
    void toString_iteratorThrowsConcurrentModificationException_propagates() {
        // Mock a ConcurrentMap whose entrySet iterator throws CME.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> brokenMap = mock(ConcurrentMap.class);
        Set<Map.Entry<Object, Object>> brokenSet = mock(Set.class);
        Iterator<Map.Entry<Object, Object>> brokenIter = mock(Iterator.class);
        when(brokenMap.entrySet()).thenReturn(brokenSet);
        when(brokenSet.iterator()).thenReturn(brokenIter);
        when(brokenIter.hasNext()).thenReturn(true);
        when(brokenIter.next()).thenThrow(new ConcurrentModificationException("iterator broken"));
        AbstractConcurrentNullSafeMap<String, String> broken = new TestMap(brokenMap);
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            // Let the static method call the real implementation, which will trigger the CME.
            mocked.when(() -> MapUtilities.mapToString(broken)).thenCallRealMethod();
            assertThrows(ConcurrentModificationException.class, broken::toString, "ConcurrentModificationException from the iterator must propagate");
        }
    }

    @Test
    void toString_entrySetReturnsNull_throwsNullPointerException() {
        // Mock a ConcurrentMap whose entrySet() returns null.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> nullSetMap = mock(ConcurrentMap.class);
        when(nullSetMap.entrySet()).thenReturn(null);
        AbstractConcurrentNullSafeMap<String, String> mapWithNullSet = new TestMap(nullSetMap);
        try (MockedStatic<MapUtilities> mocked = mockStatic(MapUtilities.class)) {
            // Let the real utility method run; it will hit NPE when accessing the null entry set.
            mocked.when(() -> MapUtilities.mapToString(mapWithNullSet)).thenCallRealMethod();
            assertThrows(NullPointerException.class, mapWithNullSet::toString, "If entrySet() returns null, toString() should result in NullPointerException");
        }
    }
}
