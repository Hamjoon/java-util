package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toFloatZero_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not use the Converter, so a mock is sufficient.
        converter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> anyInputProvider() {
        return Stream.of(// null source, null converter
        Arguments.of(null, null), // Integer source, null converter
        Arguments.of(123, null), // String source, null converter
        Arguments.of("123.45", null), // Date source, null converter
        Arguments.of(new Date(), null), // Generic Object source, null converter
        Arguments.of(new Object(), null), // null source, mock converter (no conversion performed)
        Arguments.of(null, mock(Converter.class)), // Date source, mock converter (no conversion performed)
        Arguments.of(new Date(), mock(Converter.class)));
    }

//     private static Stream<Arguments> edgeInputProvider() {
//         return Stream.of(// Boolean
//         Arguments.of(Boolean.TRUE), // BigDecimal
//         Arguments.of(new BigDecimal("123.456")), // BigInteger
//         Arguments.of(new BigInteger("12345678901234567890")), // Atomic types
//         Arguments.of(new AtomicInteger(5)), Arguments.of(new AtomicLong(10L)), Arguments.of(new AtomicBoolean(true)), // Primitive wrappers (auto‑boxing)
//         // Float primitive boxed
//         Arguments.of(1.23f), // Double primitive boxed
//         Arguments.of(2.34d), Arguments.of((short) 7), Arguments.of((byte) 9), // Char
//         Arguments.of('c'), // Array
//         Arguments.of(new int[] { 1, 2, 3 }), // Empty List
//         Arguments.of(Collections.emptyList()), // Anonymous subclass of Object
//         Arguments.of(new Object() {
// 
//             @Override
//             public String toString() {
//                 return "anon";
//             }
//         }), // Enum constant
//         Arguments.of(MyEnum.VALUE));
//     }

    @Test
    void toFloatZero_returnsZeroForNullSource() {
        Float result = NumberConversions.toFloatZero(null, converter);
        assertEquals(Float.valueOf(0.0f), result, "Expected zero Float for null source");
    }

    @Test
    void toFloatZero_returnsZeroForStringSource() {
        Float result = NumberConversions.toFloatZero("any string", converter);
        assertEquals(Float.valueOf(0.0f), result, "Expected zero Float for a String source");
    }

    @Test
    void toFloatZero_returnsZeroForNumericSource() {
        Float result = NumberConversions.toFloatZero(12345, converter);
        assertEquals(Float.valueOf(0.0f), result, "Expected zero Float for a numeric source");
    }

    @Test
    void toFloatZero_returnsZeroForFloatSource() {
        Float source = 9.87f;
        Float result = NumberConversions.toFloatZero(source, converter);
        assertEquals(Float.valueOf(0.0f), result, "Expected zero Float even when source is a Float");
    }

    @Test
    void toFloatZero_returnsSameInstanceAsCommonValues() {
        Float result = NumberConversions.toFloatZero("irrelevant", converter);
        // The implementation returns the constant from CommonValues, so identity should match.
        assertSame(CommonValues.FLOAT_ZERO, result, "Result should be the same instance as CommonValues.FLOAT_ZERO");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("anyInputProvider")
    void toFloatZero_returnsFloatZero_ForAnyInput(Object from, Converter conv) {
        Float result = NumberConversions.toFloatZero(from, conv);
        assertSame(CommonValues.FLOAT_ZERO, result, () -> "Expected the constant FLOAT_ZERO for from=" + from);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("edgeInputProvider")
    void toFloatZero_returnsFloatZero_ForEdgeInputs(Object from) {
        // Use a mock that would throw if any method were called – the method under test
        // never interacts with the converter, so no exception should be observed.
        Converter mockConverter = mock(Converter.class);
        Float result = NumberConversions.toFloatZero(from, mockConverter);
        assertSame(CommonValues.FLOAT_ZERO, result, () -> "Expected the constant FLOAT_ZERO for edge input: " + from);
        // Verify that the mock was never used.
        verifyNoInteractions(mockConverter);
    }
}