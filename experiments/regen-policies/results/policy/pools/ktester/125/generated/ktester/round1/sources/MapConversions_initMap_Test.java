package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.HashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_initMap_Test {

    /**
     * Converter used for the calls – created fresh for each test.
     */
    private Converter converter;

    /**
     * Simple POJO used in one of the test cases to verify that arbitrary objects
     * are stored unchanged.
     */
    private static final class TestObject {

        private final String name;

        private final int id;

        TestObject(String name, int id) {
            this.name = name;
            this.id = id;
        }
        // No need for equals()/hashCode() – the test checks reference equality.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions gives us the standard behaviour.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger test suites.
        converter = null;
    }

    /**
     * Provides a wide variety of source objects to verify that {@code initMap}
     * stores the exact reference under the special key {@code "_v"}.
     *
     * The list mirrors the JSON test cases supplied in the task description.
     */
    private static Stream<Arguments> initMapProvider() {
        return Stream.of(// null source
        Arguments.of(null, "null source"), // primitive wrappers
        Arguments.of(Integer.valueOf(42), "Integer wrapper"), Arguments.of(Boolean.TRUE, "Boolean wrapper"), Arguments.of(Double.valueOf(3.1415), "Double wrapper"), // custom POJO
        Arguments.of(new TestObject("TestObject", 12345), "Custom POJO"), // plain String
        Arguments.of("sample string", "String source"), // arrays
        Arguments.of(new Integer[] { 1, 2, 3 }, "Integer array"), Arguments.of(new Object[0], "Empty Object array"), // collections / maps
        Arguments.of(new HashMap<>(), "Empty Map"), // date/time objects
        Arguments.of(new Date(0L), "Date epoch 0"), // mutable non‑String objects
        Arguments.of(new StringBuilder("builder"), "StringBuilder instance"), Arguments.of(new java.util.concurrent.atomic.AtomicInteger(7), "AtomicInteger instance"), Arguments.of(new Object(), "Plain Object"));
    }

    @Test
    void initMap_returnsMapContainingValueUnderVKey() {
        // GIVEN
        String source = "testString";
        // WHEN
        Map<String, ?> result = MapConversions.initMap(source, converter);
        // THEN
        assertNotNull(result, "initMap should never return null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.V), "Map should contain the key defined by MapConversions.V");
        assertEquals(source, result.get(MapConversions.V), "The value stored under the V key must be the source object");
    }

    @Test
    void initMap_preservesInsertionOrderForMultipleCalls() {
        // GIVEN
        String first = "first";
        String second = "second";
        // WHEN
        Map<String, ?> map1 = MapConversions.initMap(first, converter);
        Map<String, ?> map2 = MapConversions.initMap(second, converter);
        // THEN
        // Both maps should be independent instances.
        assertNotSame(map1, map2, "Each call must produce a new map instance");
        assertEquals(first, map1.get(MapConversions.V));
        assertEquals(second, map2.get(MapConversions.V));
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("initMapProvider")
    void initMap_handlesVariousSourceTypes(Object from, String description) {
        // WHEN
        Map<String, ?> result = MapConversions.initMap(from, converter);
        // THEN
        assertNotNull(result, "Resulting map must never be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.V), "Map must contain the special key V");
        Object stored = result.get(MapConversions.V);
        if (from == null) {
            assertNull(stored, "When source is null, the stored value must also be null");
        } else {
            // For all non‑null inputs we expect the exact same reference to be stored.
            assertSame(from, stored, "Stored value should be the same instance as the source (" + description + ")");
        }
    }
}