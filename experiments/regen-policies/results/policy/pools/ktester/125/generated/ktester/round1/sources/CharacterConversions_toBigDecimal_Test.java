package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBigDecimal_Test {

    @Mock
    Converter // the Converter argument is not used by the method
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock is clean before each test
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was not interacted with (method should ignore it)
        verifyNoInteractions(mockConverter);
    }

    /**
     * Provides all inputs that should successfully produce a {@link BigDecimal}.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Simple Character object
        Arguments.of(Character.valueOf('A'), null, BigDecimal.valueOf(65)), // Primitive char (autoboxed)
        Arguments.of('\u0000', null, BigDecimal.valueOf(0)), // Primitive char via mock converter (to verify converter is ignored)
        Arguments.of('\u0000', mockConverterInstance(), BigDecimal.valueOf(0)), // Maximum char value (0xFFFF)
        Arguments.of('\uffff', null, BigDecimal.valueOf(65535)), // Explicit Character instance created with constructor syntax
        Arguments.of(new Character('B'), null, BigDecimal.valueOf(66)), // High‑surrogate character (U+D800)
        Arguments.of('\uD800', null, BigDecimal.valueOf(55296)), // Low‑surrogate character (U+DC00)
        Arguments.of('\uDC00', null, BigDecimal.valueOf(56320)), // Non‑ASCII character 'é' (U+00E9)
        Arguments.of('é', null, BigDecimal.valueOf(233)), // Converter that would throw if used – we still pass it
        Arguments.of(new Character('C'), mockThrowingConverter(), BigDecimal.valueOf(67)));
    }

    /**
     * Provides all inputs that should result in an exception.
     */
    private static Stream<Arguments> provideExceptionConversions() {
        return Stream.of(// Null source
        Arguments.of(null, null, NullPointerException.class), // Null source with non‑null converter
        Arguments.of(null, mockConverterInstance(), NullPointerException.class), // Wrong type: String
        Arguments.of("A", null, ClassCastException.class), // Wrong type: Integer
        Arguments.of(Integer.valueOf(123), null, ClassCastException.class), // Wrong type: char array
        Arguments.of(new char[] { 'A' }, null, ClassCastException.class), // Wrong type: generic Object
        Arguments.of(new Object(), null, ClassCastException.class), // Additional primitive wrappers and numbers
        Arguments.of(Boolean.TRUE, null, ClassCastException.class), Arguments.of(Double.valueOf(1.23), null, ClassCastException.class), Arguments.of(Byte.valueOf((byte) 5), null, ClassCastException.class), Arguments.of(Short.valueOf((short) 10), null, ClassCastException.class), Arguments.of(Long.valueOf(100L), null, ClassCastException.class), Arguments.of(Float.valueOf(3.14f), null, ClassCastException.class), // BigInteger and BigDecimal instances
        Arguments.of(new java.math.BigInteger("123"), null, ClassCastException.class), Arguments.of(new java.math.BigDecimal("45.6"), null, ClassCastException.class));
    }

    /**
     * Returns a fresh mock {@link Converter} instance (used for non‑null converter cases).
     */
    private static Converter mockConverterInstance() {
        // The test class already has a @Mock field, but static method sources cannot
        // access instance fields.  Creating a new mock here is safe because the
        // method under test never interacts with the mock.
        return mock(Converter.class);
    }

    /**
     * Returns a mock {@link Converter} that throws a {@link RuntimeException}
     * on any method invocation.  The method under test never calls the converter,
     * so the exception is never triggered – this satisfies the “throwing converter”
     * scenario from the original test description.
     */
    private static Converter mockThrowingConverter() {
        return mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter method should not be called");
        });
    }

    @Test
    void toBigDecimal_WithCharacter_ReturnsCorrectBigDecimal() {
        // given
        // Unicode value 65
        Character input = 'A';
        BigDecimal expected = BigDecimal.valueOf((int) input.charValue());
        // when
        BigDecimal result = CharacterConversions.toBigDecimal((Object) input, mockConverter);
        // then
        assertEquals(expected, result, "BigDecimal conversion of character 'A' should equal 65");
    }

    @Test
    void toBigDecimal_WithPrimitiveChar_ReturnsCorrectBigDecimal() {
        // given
        // 255 decimal
        char input = '\u00FF';
        BigDecimal expected = BigDecimal.valueOf((int) input);
        // when
        BigDecimal result = CharacterConversions.toBigDecimal((Object) input, mockConverter);
        // then
        assertEquals(expected, result, "BigDecimal conversion of primitive char 0x00FF should equal 255");
    }

    @Test
    void toBigDecimal_WithNullInput_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigDecimal(input, mockConverter), "Passing null should result in NullPointerException");
    }

    /**
     * Successful conversions – the method should return a {@link BigDecimal}
     * whose value equals the numeric Unicode code point of the supplied
     * character.
     */
    @ParameterizedTest(name = "{index}: from={0} (converter={2}) => {1}")
    @MethodSource("provideSuccessfulConversions")
    void toBigDecimal_Successful(Object from, Converter converter, BigDecimal expected) {
        BigDecimal actual = CharacterConversions.toBigDecimal(from, converter);
        assertEquals(expected, actual, () -> "Expected BigDecimal " + expected + " for input " + from);
    }

    /**
     * Cases that must result in an exception – either {@link NullPointerException}
     * (when the source object is {@code null}) or {@link ClassCastException}
     * (when the source cannot be cast to {@code char}).
     */
    @ParameterizedTest(name = "{index}: from={0} (converter={2}) => throws {1}")
    @MethodSource("provideExceptionConversions")
    void toBigDecimal_Exceptions(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterConversions.toBigDecimal(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input " + from);
    }
}
