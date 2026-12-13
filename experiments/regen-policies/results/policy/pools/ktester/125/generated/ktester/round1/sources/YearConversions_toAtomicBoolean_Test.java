package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.Year;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicBoolean_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

//     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> numericInputProvider() {
        return Stream.of(Arguments.of("Zero integer should be converted to false.", Integer.valueOf(0), false), Arguments.of("Positive integer should be converted to true.", Integer.valueOf(1), true), Arguments.of("Negative integer (non‑zero) should be converted to true.", Integer.valueOf(-5), true), Arguments.of("Zero long should be converted to false.", Long.valueOf(0L), false), Arguments.of("Large non‑zero long should be converted to true.", Long.valueOf(1234567890123L), true), Arguments.of("Maximum int value is non‑zero, therefore true.", Integer.MAX_VALUE, true), Arguments.of("Minimum int value is non‑zero, therefore true.", Integer.MIN_VALUE, true));
    }

    private static Stream<Arguments> stringInputProvider() {
        return Stream.of(Arguments.of("String \"0\" parses to zero, yielding false.", "0", false), Arguments.of("String \"42\" yields true.", "42", true), Arguments.of("String \"-7\" yields true.", "-7", true), Arguments.of("Non‑numeric string should cause NumberFormatException.", "notANumber", NumberFormatException.class));
    }

    private static Stream<Arguments> booleanInputProvider() {
        return Stream.of(Arguments.of("Boolean false is treated as zero, resulting in false.", false, false), Arguments.of("Boolean true is treated as one, resulting in true.", true, true));
    }

    private static Stream<Arguments> yearAndMapInputProvider() {
        return Stream.of(Arguments.of("Year 0 converts to int 0, yielding false.", Year.of(0), false), Arguments.of("Year 2023 converts to a non‑zero int, yielding true.", Year.of(2023), true), Arguments.of("Map containing YEAR key with value 0 results in false.", Map.of(MapConversions.YEAR, 0), false), Arguments.of("Map containing YEAR key with a non‑zero year yields true.", Map.of(MapConversions.YEAR, 1999), true));
    }

//     @Test
//     void toAtomicBoolean_returnsTrueWhenIntIsNonZero() {
//         Object source = Integer.valueOf(42);
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for non‑zero int conversion");
//     }

//     @Test
//     void toAtomicBoolean_returnsFalseWhenIntIsZero() {
//         Object source = Integer.valueOf(0);
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false for zero int conversion");
//     }

//     @Test
//     void toAtomicBoolean_returnsFalseForNullSource() {
//         Object source = null;
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertFalse(result.get(), "AtomicBoolean should be false when source is null (converted to 0)");
//     }

//     @Test
//     void toAtomicBoolean_handlesYearObject() {
//         Object source = Year.of(2023);
//         AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
//         assertNotNull(result);
//         assertTrue(result.get(), "AtomicBoolean should be true for a Year that converts to a non‑zero int");
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericInputProvider")
    void toAtomicBoolean_numericInputs(String description, Object source, boolean expected) {
        AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringInputProvider")
    void toAtomicBoolean_stringInputs(String description, Object source, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> YearConversions.toAtomicBoolean(source, converter), description);
        } else {
            AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
            assertNotNull(result);
            assertEquals(expected, result.get(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("booleanInputProvider")
    void toAtomicBoolean_booleanInputs(String description, Object source, boolean expected) {
        AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("yearAndMapInputProvider")
    void toAtomicBoolean_yearAndMapInputs(String description, Object source, boolean expected) {
        AtomicBoolean result = YearConversions.toAtomicBoolean(source, converter);
        assertNotNull(result);
        assertEquals(expected, result.get(), description);
    }

//     @Test
//     void toAtomicBoolean_nullSource_returnsFalse() {
//         AtomicBoolean result = YearConversions.toAtomicBoolean(null, converter);
//         assertNotNull(result);
//         assertFalse(result.get(), "Null source should be treated as zero, producing false.");
//     }

//     @Test
//     void toAtomicBoolean_converterForcesZero_resultsFalse(@Mock Converter mockConverter) {
//         when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(0);
//         AtomicBoolean result = YearConversions.toAtomicBoolean("anyValue", mockConverter);
//         assertNotNull(result);
//         assertFalse(result.get(), "Converter forcing 0 should produce false.");
//     }

//     @Test
//     void toAtomicBoolean_converterForcesOne_resultsTrue(@Mock Converter mockConverter) {
//         when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(1);
//         AtomicBoolean result = YearConversions.toAtomicBoolean("anyValue", mockConverter);
//         assertNotNull(result);
//         assertTrue(result.get(), "Converter forcing 1 should produce true.");
//     }

//     @Test
//     void toAtomicBoolean_converterThrows_propagatesException(@Mock Converter mockConverter) {
//         when(mockConverter.convert(any(), eq(Integer.class))).thenThrow(new ConversionException("forced failure"));
//         assertThrows(ConversionException.class, () -> YearConversions.toAtomicBoolean("trigger", mockConverter), "Exception from converter should be propagated.");
//     }

//     @Test
//     void toAtomicBoolean_unsupportedObject_throwsIllegalArgumentException() {
//         Object unsupported = new Object();
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(unsupported, converter), "Unsupported object type should cause IllegalArgumentException.");
//     }

//     @Test
//     void toAtomicBoolean_unsupportedArray_throwsIllegalArgumentException() {
//         int[] array = { 1, 2, 3 };
//         assertThrows(IllegalArgumentException.class, () -> YearConversions.toAtomicBoolean(array, converter), "Array types are not supported for int conversion and should raise IllegalArgumentException.");
//     }
}