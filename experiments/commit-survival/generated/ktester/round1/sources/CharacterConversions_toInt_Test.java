package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toInt_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will initialise the @Mock fields automatically.
        // Ensure the mock is not null (defensive check).
        assertNotNull(mockConverter, "Mocked Converter should be initialised by Mockito");
    }

    static Stream<Arguments> validCharacterProvider() {
        return Stream.of(// Unicode 65
        Arguments.of('A', 65), // Greek capital omega
        Arguments.of('Ω', 937));
    }

    static Stream<Arguments> numericNarrowingProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(65), 65), Arguments.of(Integer.valueOf(66), 66), Arguments.of(Double.valueOf(65.0), 65), Arguments.of(Double.valueOf(65.9), 65), Arguments.of(Float.valueOf(65.0f), 65), // 1234567890123 % 2^16 = 525
        Arguments.of(Long.valueOf(1234567890123L), 525));
    }

    static Stream<Arguments> overflowSignProvider() {
        return Stream.of(// wraps to 0
        Arguments.of(Integer.valueOf(65535), 65535), // -1 → 0xFFFF
        Arguments.of(Integer.valueOf(65536), 0), Arguments.of(Integer.valueOf(-1), 65535));
    }

    static Stream<Arguments> negativeValuesProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(-2), 65534), Arguments.of(Integer.valueOf(-32768), 32768));
    }

    static Stream<Arguments> byteShortProvider() {
        return Stream.of(Arguments.of(Byte.valueOf((byte) 127), 127), Arguments.of(Short.valueOf((short) 300), 300));
    }

    static Stream<Arguments> floatProvider() {
        return Stream.of(Arguments.of(65.5f, 65), Arguments.of(65535.9f, 65535), Arguments.of(-1.5f, 65535), // 70000 % 65536 = 4464
        Arguments.of(70000.0f, 4464));
    }

    static Stream<Arguments> doubleProvider() {
        return Stream.of(Arguments.of(-1.5, 65535), Arguments.of(70000.0, 4464));
    }

//     static Stream<Arguments> invalidTypeProvider() {
//         return Stream.of(Arguments.of(Boolean.TRUE), Arguments.of(new HashMap<>()), Arguments.of("test"), Arguments.of(new BigInteger("123")), Arguments.of(new BigDecimal("123.45")), Arguments.of(new AtomicInteger(5)), Arguments.of(new AtomicLong(5L)), Arguments.of(new AtomicBoolean(true)), Arguments.of(new int[] { 1, 2, 3 }), Arguments.of(ExampleEnum.VALUE), Arguments.of(new Date()), Arguments.of(new StringBuilder("test")));
//     }

    @Test
    @DisplayName("toInt returns the Unicode code point of a Character")
    void toInt_withCharacter_returnsIntValue() {
        // GIVEN
        // Unicode 65
        Character input = 'A';
        // WHEN
        int result = CharacterConversions.toInt(input, mockConverter);
        // THEN
        assertEquals(65, result, "The int value of character 'A' should be 65");
    }

    @Test
    @DisplayName("toInt with a primitive char (autoboxed) returns correct int")
    void toInt_withCharAutoboxed_returnsIntValue() {
        // GIVEN
        // Unicode 122
        char input = 'z';
        // WHEN
        // autoboxes to Character
        int result = CharacterConversions.toInt(input, mockConverter);
        // THEN
        assertEquals(122, result, "The int value of character 'z' should be 122");
    }

    @Test
    @DisplayName("toInt throws ClassCastException when input is not a Character")
    void toInt_withInvalidType_throwsClassCastException() {
        // GIVEN
        Integer invalidInput = 123;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toInt(invalidInput, mockConverter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    @Test
    @DisplayName("toInt throws NullPointerException when input is null")
    void toInt_withNullInput_throwsNullPointerException() {
        // GIVEN
        Object nullInput = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toInt(nullInput, mockConverter), "Casting null to char should result in NullPointerException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] char ''{0}'' → {1}")
    @MethodSource("validCharacterProvider")
    void toInt_validCharacter(Object input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("numericNarrowingProvider")
    void toInt_numericNarrowing(Object input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("overflowSignProvider")
    void toInt_overflowAndSign(Object input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Zero input yields zero")
    void toInt_zeroInput() {
        int result = CharacterConversions.toInt(Integer.valueOf(0), mockConverter);
        assertEquals(0, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("negativeValuesProvider")
    void toInt_negativeValues(Object input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} ({1}) → {2}")
    @MethodSource("byteShortProvider")
    void toInt_byteAndShort(Object input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0}f → {1}")
    @MethodSource("floatProvider")
    void toInt_floatInputs(Float input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("doubleProvider")
    void toInt_doubleInputs(Double input, int expected) {
        int result = CharacterConversions.toInt(input, mockConverter);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Non‑null Converter is ignored")
    void toInt_converterIgnored() {
        int result = CharacterConversions.toInt('Z', mockConverter);
        assertEquals(90, result);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} throws ClassCastException")
    @MethodSource("invalidTypeProvider")
    void toInt_invalidTypes(Object input) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toInt(input, mockConverter));
    }
}