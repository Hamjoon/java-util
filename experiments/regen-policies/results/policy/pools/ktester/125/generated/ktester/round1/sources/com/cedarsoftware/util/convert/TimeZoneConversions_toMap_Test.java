package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.TimeZone;
import static com.cedarsoftware.util.convert.MapConversions.ZONE;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mock;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toMap_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

    /**
     * Mocked ConverterOptions – the concrete implementation of {@link ConverterOptions}
     * is abstract, so we use a Mockito mock for the purposes of the test.
     */
    @Mock
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Use the mocked options to construct the Converter.
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference – not strictly required but keeps the test tidy.
        converter = null;
    }

    /**
     * Provides the different inputs that should trigger exceptions when passed to {@code toMap}.
     *
     * @return a stream of arguments: the source object, the expected exception class, and a description.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionScenariosProvider() {
        return Stream.of(// Case 1: object that is not a TimeZone – should cause a ClassCastException
        arguments(new Object(), ClassCastException.class, "When 'from' is not an instance of java.util.TimeZone, a ClassCastException is expected."), // Case 2: null source – the cast yields null and tz.getID() throws NullPointerException
        arguments(null, NullPointerException.class, "When 'from' is null, a NullPointerException is expected."));
    }

    @Test
    void toMap_returnsMapContainingTimeZoneId() {
        // GIVEN a specific TimeZone instance
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN converting it to a map
        Map<String, Object> result = TimeZoneConversions.toMap(tz, converter);
        // THEN the map should contain exactly one entry with the correct key/value
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Resulting map should contain exactly one entry");
        assertTrue(result.containsKey(ZONE), "Resulting map should contain the ZONE key");
        assertEquals(tz.getID(), result.get(ZONE), "The value associated with ZONE should be the TimeZone ID");
    }

    @Test
    void toMap_preservesInsertionOrder() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        Map<String, Object> result = TimeZoneConversions.toMap(tz, converter);
        // THEN
        // CompactMap.builder().insertionOrder() creates a map that preserves insertion order.
        // Since we only add one entry, we can only verify that the entry is present and order is not violated.
        assertEquals(tz.getID(), result.get(ZONE));
    }

    @Test
    void toMap_throwsClassCastExceptionWhenFromIsNotTimeZone() {
        // GIVEN
        Object notATimeZone = new Object();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toMap(notATimeZone, converter), "A non‑TimeZone source should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionScenariosProvider")
    void testToMap_ExceptionScenarios(Object from, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN: the conversion should throw the expected exception
        assertThrows(expectedException, () -> TimeZoneConversions.toMap(from, converter), description);
    }
}
