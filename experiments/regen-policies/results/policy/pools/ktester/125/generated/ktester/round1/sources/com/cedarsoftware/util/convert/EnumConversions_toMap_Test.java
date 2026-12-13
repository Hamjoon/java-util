package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnumConversions_toMap_Test {

    @Mock
    private Converter // Converter is not used by the method, a mock is sufficient
    mockConverter;

    /**
     * A dummy {@link Converter} implementation – the method under test ignores it.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the mock reference (helps GC in larger suites)
        mockConverter = null;
    }

//     private static Stream<Arguments> validEnumProvider() {
//         return Stream.of(Arguments.of("Converts Color.RED", Color.RED), Arguments.of("Converts Color.BLUE", Color.BLUE), Arguments.of("Converts Day.MONDAY", Day.MONDAY), Arguments.of("Converts Day.TUESDAY", Day.TUESDAY), Arguments.of("Converts Season.SUMMER (enum with extra fields)", Season.SUMMER));
//     }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("String that is not an enum", "not-an-enum"), Arguments.of("Integer value", 123));
    }

//     @Test
//     void toMap_returnsMapContainingEnumName() {
//         // GIVEN
//         SampleEnum enumValue = SampleEnum.TWO;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumValue, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey("name"), "Map must contain the key \"name\"");
//         assertEquals(enumValue.name(), result.get("name"), "The value for \"name\" must match Enum.name()");
//     }

    @Test
    void toMap_withNonEnum_throwsClassCastException() {
        // GIVEN
        Object notAnEnum = "I am not an enum";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> EnumConversions.toMap(notAnEnum, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for successful enum → map conversion
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validEnumProvider")
    void toMap_validEnumConversion(String description, Enum<?> enumValue) {
        // WHEN
        Map<String, Object> result = EnumConversions.toMap(enumValue, mockConverter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(enumValue.name(), result.get("name"), "The map must contain the enum constant's name");
    }

    /* --------------------------------------------------------------
     *  Null source object – expect NullPointerException from the cast
     * -------------------------------------------------------------- */
    @Test
    void toMap_nullEnumInput_throwsNullPointerException() {
        // GIVEN
        Object nullEnum = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EnumConversions.toMap(nullEnum, mockConverter), "Passing null should result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid source types – expect ClassCastException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidTypeProvider")
    void toMap_invalidTypeInput_throwsClassCastException(String description, Object invalidInput) {
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> EnumConversions.toMap(invalidInput, mockConverter), "Non‑enum input should cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Non‑null Converter argument – method must ignore it
     * -------------------------------------------------------------- */
//     @Test
//     void toMap_nonNullConverter_isIgnored() {
//         // GIVEN
//         Day enumValue = Day.MONDAY;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumValue, mockConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals(enumValue.name(), result.get("name"));
//     }

    /* --------------------------------------------------------------
     *  Verify that the returned map is mutable after conversion
     * -------------------------------------------------------------- */
//     @Test
//     void toMap_returnedMapIsMutable() {
//         // GIVEN
//         Day enumValue = Day.TUESDAY;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumValue, mockConverter);
//         // mutate the map
//         result.put("extra", "value");
//         // THEN
//         assertEquals(2, result.size(), "Map should contain the original entry plus the added one");
//         assertEquals("value", result.get("extra"));
//         assertEquals(enumValue.name(), result.get("name"));
//     }

    /* --------------------------------------------------------------
     *  Ensure each call returns a distinct map instance
     * -------------------------------------------------------------- */
//     @Test
//     void toMap_twoCallsProduceDistinctMaps() {
//         // GIVEN
//         Color enumValue = Color.RED;
//         // WHEN
//         Map<String, Object> first = EnumConversions.toMap(enumValue, mockConverter);
//         Map<String, Object> second = EnumConversions.toMap(enumValue, mockConverter);
//         // THEN
//         assertNotSame(first, second, "Each invocation must return a new map instance");
//         // Mutate one map and verify the other is unaffected
//         first.put("extra", "foo");
//         assertFalse(second.containsKey("extra"), "Modifying one map must not affect the other");
//     }

    /* --------------------------------------------------------------
     *  Enum with additional fields – only the name should be exposed
     * -------------------------------------------------------------- */
//     @Test
//     void toMap_enumWithAdditionalFields_exposesOnlyName() {
//         // GIVEN
//         Season enumValue = Season.SUMMER;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumValue, mockConverter);
//         // THEN
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertEquals(enumValue.name(), result.get("name"));
//         assertFalse(result.containsKey("description"), "Additional enum fields must not be present in the map");
//     }
}