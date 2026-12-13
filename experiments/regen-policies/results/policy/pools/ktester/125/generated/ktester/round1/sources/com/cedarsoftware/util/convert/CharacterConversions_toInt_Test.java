package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toInt_Test {

    /**
     * A mock {@link Converter} – the implementation does not use it, but it is required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies all test cases extracted from the provided JSON.
     */
    private static Stream<Arguments> provideToIntCases() {
        // A dummy Converter instance – the method under test ignores the converter for Character inputs.
        // concrete instance via anonymous subclass
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Valid Character objects
        arguments("Valid Character 'A' – Unicode 65", Character.valueOf('A'), null, 65), arguments("Valid Character '0' – Unicode 48 with non‑null Converter", Character.valueOf('0'), dummyConverter, 48), // Edge characters
        arguments("Minimum char value '\\u0000' – should return 0", Character.valueOf('\u0000'), null, 0), arguments("Maximum char value '\\uffff' – should return 65535", Character.valueOf('\uffff'), null, 65535), arguments("Space character ' ' – Unicode 32 with non‑null Converter", Character.valueOf(' '), dummyConverter, 32), arguments("Newline character '\\n' – Unicode 10", Character.valueOf('\n'), null, 10), // Valid Character with a Converter that would throw if used (method ignores it)
        arguments("Valid Character 'Z' with dummy Converter – should ignore Converter", Character.valueOf('Z'), dummyConverter, 90), // Null input
        arguments("Null input – should throw NullPointerException", null, null, NullPointerException.class), // Invalid source types – all must throw ClassCastException
        arguments("Integer input – should throw ClassCastException", Integer.valueOf(5), null, ClassCastException.class), arguments("String input – should throw ClassCastException", "B", null, ClassCastException.class), arguments("Boolean TRUE – should throw ClassCastException", Boolean.TRUE, null, ClassCastException.class), arguments("Double input – should throw ClassCastException", Double.valueOf(3.14), null, ClassCastException.class), arguments("Object instance – should throw ClassCastException", new Object(), null, ClassCastException.class), arguments("Short input – should throw ClassCastException", Short.valueOf((short) 1), null, ClassCastException.class), arguments("Byte input – should throw ClassCastException", Byte.valueOf((byte) 2), null, ClassCastException.class), arguments("Long input – should throw ClassCastException", Long.valueOf(123L), null, ClassCastException.class), arguments("Float input – should throw ClassCastException", Float.valueOf(1.23f), null, ClassCastException.class), arguments("BigInteger input – should throw ClassCastException", java.math.BigInteger.valueOf(10), null, ClassCastException.class), arguments("BigDecimal input – should throw ClassCastException", java.math.BigDecimal.valueOf(10.5), null, ClassCastException.class), arguments("AtomicInteger input – should throw ClassCastException", new java.util.concurrent.atomic.AtomicInteger(5), null, ClassCastException.class), arguments("AtomicLong input – should throw ClassCastException", new java.util.concurrent.atomic.AtomicLong(5L), null, ClassCastException.class), arguments("AtomicBoolean input – should throw ClassCastException", new java.util.concurrent.atomic.AtomicBoolean(true), null, ClassCastException.class));
    }

    @Test
    void toInt_givenCharacter_returnsCorrectIntValue() {
        // GIVEN
        Character input = 'A';
        // WHEN
        int result = CharacterConversions.toInt(input, mockConverter);
        // THEN
        assertEquals(65, result, "The int value of character 'A' should be 65");
    }

    @Test
    void toInt_givenNumericCharacter_returnsCorrectIntValue() {
        // GIVEN
        Character input = '0';
        // WHEN
        int result = CharacterConversions.toInt(input, mockConverter);
        // THEN
        assertEquals(48, result, "The int value of character '0' should be 48");
    }

    @Test
    void toInt_givenNull_throwsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toInt(input, mockConverter), "Casting null to char should throw NullPointerException");
    }

    @Test
    void toInt_givenNonCharacterObject_throwsClassCastException() {
        // GIVEN
        Object input = "not a char";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toInt(input, mockConverter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON block.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>description – used only for readability in the test report.</li>
     *   <li>the {@code from} argument (may be {@code null}).</li>
     *   <li>the {@code converter} argument (may be {@code null} or a dummy implementation).</li>
     *   <li>the expected outcome – either an {@link Integer} result or a {@link Class} of the expected exception.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideToIntCases")
    void toInt_parameterized(String description, Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> CharacterConversions.toInt(from, converter), description);
        } else {
            // Expected a successful int conversion.
            int expectedInt = (Integer) expected;
            int result = CharacterConversions.toInt(from, converter);
            assertEquals(expectedInt, result, description);
        }
    }
}
