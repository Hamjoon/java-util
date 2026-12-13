package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toDouble_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    /**
     * A simple non‑null Converter instance used for the “converter ignored” case.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------
     *  Helper mock converter class for the “converter ignored” test
     * -------------------------------------------------------------- */
//     private static class MockConverter extends Converter {
        // No additional behaviour needed – the method under test never calls any Converter API.
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Character 'A' -> 65.0, converter null
        arguments(Character.valueOf('A'), null, 65.0, "Convert Character('A') to 65.0"), // Null character '\u0000' -> 0.0, converter null
        arguments(Character.valueOf('\u0000'), null, 0.0, "Convert Character('\\u0000') to 0.0"), // Maximum char value '\uffff' -> 65535.0, converter null
        arguments(Character.valueOf('\uffff'), null, 65535.0, "Convert Character('\\uffff') to 65535.0"), // Character 'B' with a non‑null mock converter (ignored)
        arguments(Character.valueOf('B'), DUMMY_CONVERTER, 66.0, "Converter argument ignored; Character('B') converts to 66.0"));
    }

    private static Stream<Arguments> provideInvalidTypeConversions() {
        return Stream.of(arguments(Integer.valueOf(65), null, ClassCastException.class, "Integer cannot be cast to char"), arguments("A", null, ClassCastException.class, "String cannot be cast to char"), arguments(new Object(), null, ClassCastException.class, "Generic Object cannot be cast to char"), arguments(Long.valueOf(65L), null, ClassCastException.class, "Long cannot be cast to char"), arguments(Short.valueOf((short) 65), null, ClassCastException.class, "Short cannot be cast to char"), arguments(Byte.valueOf((byte) 65), null, ClassCastException.class, "Byte cannot be cast to char"), arguments(Float.valueOf(65.0f), null, ClassCastException.class, "Float cannot be cast to char"), arguments(Double.valueOf(65.0), null, ClassCastException.class, "Double cannot be cast to char"), arguments(Boolean.TRUE, null, ClassCastException.class, "Boolean cannot be cast to char"), arguments(BigInteger.valueOf(65), null, ClassCastException.class, "BigInteger cannot be cast to char"), arguments(BigDecimal.valueOf(65), null, ClassCastException.class, "BigDecimal cannot be cast to char"), arguments(new AtomicInteger(65), null, ClassCastException.class, "AtomicInteger cannot be cast to char"), arguments(new AtomicLong(65L), null, ClassCastException.class, "AtomicLong cannot be cast to char"), arguments(new char[] { 'A' }, null, ClassCastException.class, "char[] cannot be cast to char"));
    }

    @Test
    void toDouble_withCharacter_returnsCorrectDouble() {
        // given
        // Unicode value 90
        Character input = 'Z';
        // when
        double result = CharacterConversions.toDouble(input, mockConverter);
        // then
        assertEquals((double) input.charValue(), result, "The double value should match the numeric value of the character");
    }

    @Test
    void toDouble_withNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(input, mockConverter), "Passing null should result in a NullPointerException");
    }

    @Test
    void toDouble_withInvalidType_throwsClassCastException() {
        // given
        Object input = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toDouble(input, mockConverter), "Passing a non‑character object should cause a ClassCastException");
    }

    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideSuccessfulConversions")
    void toDouble_successfulConversions(Object from, Converter converter, double expected, String description) {
        // when
        double result = CharacterConversions.toDouble(from, converter);
        // then
        assertEquals(expected, result, 0.0, () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @Test
    void toDouble_nullFrom_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(input, null), "Passing null as the source object should result in NullPointerException");
    }

    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideInvalidTypeConversions")
    void toDouble_invalidTypes(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toDouble(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}