package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.when;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toCharacter_Test {

    /**
     * The Converter instance used for the tests.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach(@Mock ConverterOptions mockOptions) {
        // The Converter constructor expects a ConverterOptions instance.
        // We mock it and make it return an empty overrides map.
        @SuppressWarnings("unchecked")
        Map<Entry<Class<?>, Class<?>>, Convert<?>> emptyOverrides = Collections.emptyMap();
        // Mockito needs the exact generic type, so we cast the empty map.
        when(mockOptions.getConverterOverrides()).thenReturn((Map) emptyOverrides);
        converter = new Converter(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        converter = null;
    }

    static Stream<Arguments> validConversionProvider() {
        return Stream.of(// zero – lowest valid value
        Arguments.of(0, '\u0000'), // typical ASCII values
        Arguments.of(65, 'A'), Arguments.of("66", 'B'), // maximum char value
        Arguments.of(Character.MAX_VALUE, '\uffff'), // a Long within range
        Arguments.of(97L, 'a'));
    }

    static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(// just above the max value
        Arguments.of(Character.MAX_VALUE + 1L), // a large positive long
        Arguments.of(1234567890123L), // a numeric string that parses to a too‑large value
        Arguments.of("70000"));
    }

    static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of(true, Boolean.class), Arguments.of(new Object(), Object.class));
    }

    @Test
    void toCharacter_fromIntegerWithinRange_returnsCorrectChar() {
        Integer source = 65;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('A', result);
    }

    @Test
    void toCharacter_fromLongWithinRange_returnsCorrectChar() {
        Long source = 97L;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('a', result);
    }

    @Test
    void toCharacter_fromStringWithinRange_returnsCorrectChar() {
        String source = "66";
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('B', result);
    }

    @Test
    void toCharacter_fromZero_returnsNullChar() {
        Integer source = 0;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('\u0000', result);
    }

    @Test
    void toCharacter_fromIntegerAboveRange_throwsIllegalArgumentException() {
        Integer source = Character.MAX_VALUE + 1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_fromNegativeInteger_throwsIllegalArgumentException() {
        Integer source = -5;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    /**
     * Verifies that numeric and numeric‑String inputs that are within the {@code char}
     * range are correctly converted.
     */
    @ParameterizedTest(name = "[{index}] from={0} → expected=''{1}''")
    @MethodSource("validConversionProvider")
    void toCharacter_validValues_returnsExpectedChar(Object from, char expected) {
        char result = NumberConversions.toCharacter(from, converter);
        assertEquals(expected, result);
    }

    /**
     * Ensures that values outside the {@code char} range trigger an
     * {@link IllegalArgumentException} with an appropriate message.
     */
    @ParameterizedTest(name = "[{index}] from={0} → IllegalArgumentException")
    @MethodSource("outOfRangeProvider")
    void toCharacter_outOfRangeValues_throwsIllegalArgumentException(Object from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toCharacter(null, converter));
    }

    @Test
    void toCharacter_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> NumberConversions.toCharacter(65, null));
    }

    @ParameterizedTest(name = "[{index}] from={0} (type={1}) → IllegalArgumentException")
    @MethodSource("invalidTypeProvider")
    void toCharacter_invalidTypes_throwsIllegalArgumentException(Object from, Class<?> type) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
        assertNotNull(ex.getMessage());
    }

    @Test
    void toCharacter_nonNumericString_throwsNumberFormatException() {
        String source = "abc";
        assertThrows(NumberFormatException.class, () -> NumberConversions.toCharacter(source, converter));
    }
}
