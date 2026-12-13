package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnumConversions_toMap_Test {

    @Mock
    Converter // Converter is not used by the method but required by the signature
    converter;

    @Mock
    Converter // injected by Mockito; not used by the method
    mockConverter;

    /**
     * A dummy {@link Converter} implementation – does nothing.
     */
//     private static class DummyConverter extends Converter {
        // No additional behaviour required for the tests.
    }

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Enum<?> enumValue;

        final Converter converter;

        final String expectedName;

        ArgumentsHolder(Enum<?> enumValue, Converter converter, String expectedName) {
            this.enumValue = enumValue;
            this.converter = converter;
            this.expectedName = expectedName;
        }
    }

    /**
     * Creates a {@link Converter} mock that throws if any method is invoked.
     */
    private static Converter throwingConverter() {
        // Any interaction with this mock will throw, proving that EnumConversions ignores it.
        return mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be invoked");
        });
    }

    /**
     * Stream of successful conversion test data (enum instance → expected name).
     */
//     private static Stream<ArgumentsHolder> successfulConversionProvider() {
//         return Stream.of(new ArgumentsHolder(Day.MONDAY, null, "MONDAY"), new ArgumentsHolder(Color.BLUE, mock(Converter.class), "BLUE"), new ArgumentsHolder(Status.ACTIVE, null, "ACTIVE"));
//     }

//     @Test
//     void toMap_returnsMapContainingEnumName() {
//         // given
//         TestEnum enumInstance = TestEnum.VALUE1;
//         // when
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, converter);
//         // then
//         assertNotNull(result, "Resulting map should not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertEquals(enumInstance.name(), result.get("name"), "Map should contain the enum name under key 'name'");
//     }

    @Test
    void toMap_nonEnum_throwsClassCastException() {
        // given
        Object notAnEnum = "I am not an enum";
        // when / then
        assertThrows(ClassCastException.class, () -> EnumConversions.toMap(notAnEnum, converter), "Passing a non‑enum object should result in ClassCastException");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // given
        Object nullObject = null;
        // when / then
        assertThrows(NullPointerException.class, () -> EnumConversions.toMap(nullObject, converter), "Passing null as the source should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] Convert {0} with converter {1}")
    @MethodSource("successfulConversionProvider")
    void toMap_successfulConversion(ArgumentsHolder holder) {
        // given
        Enum<?> enumInstance = holder.enumValue;
        Converter conv = holder.converter;
        // when
        Map<String, Object> result = EnumConversions.toMap(enumInstance, conv);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(holder.expectedName, result.get("name"), "Map should contain the enum name under key 'name'");
        assertTrue(result instanceof CompactLinkedMap, "Returned map should be an instance of CompactLinkedMap");
    }

//     @Test
//     void toMap_returnsFreshMapEachCall() {
//         // given
//         Day firstEnum = Day.WEDNESDAY;
//         // same constant, different call
//         Day secondEnum = Day.WEDNESDAY;
//         // when
//         Map<String, Object> firstMap = EnumConversions.toMap(firstEnum, null);
//         Map<String, Object> secondMap = EnumConversions.toMap(secondEnum, null);
//         // mutate first map
//         firstMap.put("extra", "value");
//         // then
//         assertEquals(1, secondMap.size(), "Second map should remain unaffected by modifications to the first map");
//         assertFalse(secondMap.containsKey("extra"), "Second map must not contain keys added to the first map");
//     }

//     @Test
//     void toMap_converterIgnoredEvenIfThrowing() {
//         // given
//         Color enumInstance = Color.RED;
//         // will throw on any interaction
//         Converter throwing = throwingConverter();
//         // when
//         Map<String, Object> result = EnumConversions.toMap(enumInstance, throwing);
//         // then
//         assertNotNull(result);
//         assertEquals("RED", result.get("name"), "Method must ignore the converter and still return the correct enum name");
//     }
}