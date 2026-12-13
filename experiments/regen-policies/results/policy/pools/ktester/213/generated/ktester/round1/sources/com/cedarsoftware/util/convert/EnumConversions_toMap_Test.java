package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.LinkedHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EnumConversions_toMap_Test {

    @Mock
    private Converter // Not used by the method but required by signature
    mockConverter;

    /**
     * A simple {@link Converter} instance – never used by EnumConversions.toMap.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /**
     * A dummy {@link Converter} implementation – does nothing.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    /**
     * A {@link Converter} that throws if any method is invoked.
     * Since {@code EnumConversions.toMap} never touches the converter,
     * the test should complete without an exception.
     */
//     private static class ExplodingConverter extends Converter {

        @Override
        public String toString() {
            throw new RuntimeException("ExplodingConverter should not be used");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock has no unexpected behavior
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never interacts with the mock converter
        verifyNoInteractions(mockConverter);
    }

    /**
     * Provides valid enum instances together with a description of the
     * converter argument (null or a dummy implementation).
     */
//     private static Stream<Arguments> validEnumProvider() {
//         return Stream.of(// case 1 – null converter is acceptable
//         Arguments.of(Day.MONDAY, null, "MONDAY"), // case 2 – non‑null converter (mock) is ignored
//         Arguments.of(Day.TUESDAY, mock(Converter.class), "TUESDAY"));
//     }

//     @Test
//     void toMap_returnsMapContainingEnumName() {
//         // GIVEN
//         SampleEnum enumInstance = SampleEnum.ONE;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);
//         // THEN
//         assertNotNull(result, "Resulting map should not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey("name"), "Map should contain the key 'name'");
//         assertEquals("ONE", result.get("name"), "The value for key 'name' should match enum name");
//     }

    @Test
    void toMap_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EnumConversions.toMap(nullSource, mockConverter), "Calling toMap with a null source should throw NullPointerException");
    }

    @Test
    void toMap_nonEnumSource_throwsClassCastException() {
        // GIVEN
        String notAnEnum = "not-an-enum";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> EnumConversions.toMap(notAnEnum, mockConverter), "Calling toMap with a non‑enum source should throw ClassCastException");
    }

//     @ParameterizedTest(name = "[{index}] toMap({0}, converter={1}) → name={2}")
//     @MethodSource("validEnumProvider")
//     void toMap_validEnum_returnsMapWithName(Day enumInstance, Converter converter, String expectedName) {
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, converter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey("name"), "Map must contain the key 'name'");
//         assertEquals(expectedName, result.get("name"), "The value for key 'name' must match the enum constant name");
//     }

    @Test
    void toMap_invalidEnumSource_throwsClassCastException() {
        // GIVEN
        Integer notAnEnum = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> EnumConversions.toMap(notAnEnum, mockConverter), "Calling toMap with an Integer source should throw ClassCastException");
    }

//     @Test
//     void toMap_returnsLinkedHashMapPreservingInsertionOrder() {
//         // GIVEN
//         Day enumInstance = Day.FRIDAY;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);
//         // THEN
//         assertTrue(result instanceof LinkedHashMap, "The returned map should be a LinkedHashMap to preserve insertion order");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertEquals("FRIDAY", result.get("name"));
//     }

//     @Test
//     void toMap_twoSeparateCallsProduceDistinctMapInstances() {
//         // GIVEN
//         Day enumInstance = Day.SATURDAY;
//         // WHEN
//         Map<String, Object> first = EnumConversions.toMap(enumInstance, mockConverter);
//         Map<String, Object> second = EnumConversions.toMap(enumInstance, mockConverter);
//         // THEN
//         assertNotSame(first, second, "Each invocation must return a new map instance");
//         // Also ensure both maps contain the correct data
//         assertEquals("SATURDAY", first.get("name"));
//         assertEquals("SATURDAY", second.get("name"));
//     }

//     @Test
//     void toMap_withExplodingConverter_ignoresConverter() {
//         // GIVEN
//         Day enumInstance = Day.SUNDAY;
//         // Create a mock that throws on any interaction – should never be called.
//         Converter exploding = mock(Converter.class, invocation -> {
//             throw new RuntimeException("ExplodingConverter should not be used");
//         });
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, exploding);
//         // THEN
//         assertNotNull(result);
//         assertEquals("SUNDAY", result.get("name"));
//         // No exception means the converter was truly ignored
//     }

//     @Test
//     void toMap_usesEnumNameEvenWhenToStringIsOverridden() {
//         // GIVEN
//         // toString() returns "Color-blue"
//         Color enumInstance = Color.BLUE;
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, mockConverter);
//         // THEN
//         assertEquals("BLUE", result.get("name"), "EnumConversions.toMap must use Enum.name(), not toString()");
//     }

//     @Test
//     void toMap_withDummyConverter_ignoresConverter() {
//         // GIVEN
//         Day enumInstance = Day.SUNDAY;
//         // a harmless mock
//         Converter dummy = mock(Converter.class);
//         // WHEN
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, dummy);
//         // THEN
//         assertNotNull(result);
//         assertEquals("SUNDAY", result.get("name"));
//         // No exception means the converter was truly ignored
//     }
}