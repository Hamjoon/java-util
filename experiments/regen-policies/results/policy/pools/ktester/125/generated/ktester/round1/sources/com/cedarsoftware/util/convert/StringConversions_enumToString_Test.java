package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_enumToString_Test {

    /**
     * The {@link Converter} is not used by the method, but we provide a mock to satisfy the signature.
     */
    @Mock
    Converter converter;

    /**
     * The {@link Converter} is not used by the method, but we provide a mock to satisfy the signature.
     */
    @Mock
    Converter unusedMockConverter;

    /**
     * Supplies the arguments for {@link #enumToStringVarious(Object, Converter, Object)}.
     *
     * <p>Each {@link Arguments} entry corresponds to a test case from the supplied JSON.</p>
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> enumToStringProvider() {
//         // A harmless mock – the method under test never calls any method on it.
//         Converter harmlessMock = mock(Converter.class);
//         // A mock that throws on any interaction – used to prove that the method does not touch the converter.
//         Converter throwingMock = mock(Converter.class);
//         doThrow(new RuntimeException("Converter should not be invoked")).when(throwingMock).convert(any(), any());
//         return Stream.of(// Normal case – a valid enum constant is supplied; the method should return the enum name.
//         org.junit.jupiter.params.provider.Arguments.of(Day.MONDAY, null, "MONDAY"), // Null `from` argument – should throw NullPointerException.
//         org.junit.jupiter.params.provider.Arguments.of(null, null, NullPointerException.class), // Non‑enum object – the cast to Enum<?> fails, resulting in a ClassCastException.
//         org.junit.jupiter.params.provider.Arguments.of("STRING", null, ClassCastException.class), // Verify that the `converter` argument is ignored; even when a non‑null Converter is supplied
//         // the result is still the enum name.
//         org.junit.jupiter.params.provider.Arguments.of(Day.FRIDAY, harmlessMock, "FRIDAY"), // Enum overrides toString(): even though Color.GREEN.toString() would return a custom string,
//         // enumToString uses Enum.name() and must return the exact constant name.
//         org.junit.jupiter.params.provider.Arguments.of(Color.GREEN, null, "GREEN"), // Converter argument is ignored: the supplied Converter throws an exception if any of its
//         // methods are invoked. enumToString must not call the converter, so the call succeeds.
//         org.junit.jupiter.params.provider.Arguments.of(Color.RED, throwingMock, "RED"), // Enum constant with special characters in its name.
//         org.junit.jupiter.params.provider.Arguments.of(Special.$VALUE$, null, "$VALUE$"), // Enum constant containing underscores. Confirms that underscores are preserved.
//         org.junit.jupiter.params.provider.Arguments.of(Special.A_B_C, null, "A_B_C"));
//     }

//     @Test
//     void enumToStringReturnsEnumName_ForDayEnum() {
//         // given
//         Day day = Day.MONDAY;
//         // when
//         String result = StringConversions.enumToString(day, unusedMockConverter);
//         // then
//         assertEquals("MONDAY", result);
//     }

//     @Test
//     void enumToStringReturnsEnumName_ForColorEnum() {
//         // given
//         Color color = Color.BLUE;
//         // when
//         String result = StringConversions.enumToString(color, unusedMockConverter);
//         // then
//         assertEquals("BLUE", result);
//     }

    @Test
    void enumToStringThrowsNullPointerException_WhenSourceIsNull() {
        // given
        Object nullEnum = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.enumToString(nullEnum, unusedMockConverter));
    }

    /**
     * Parameterised test that covers all scenarios described in the JSON test case list.
     *
     * <ul>
     *   <li>Valid enum constants – the method must return the exact {@code name()}.</li>
     *   <li>Null source – a {@link NullPointerException} is expected.</li>
     *   <li>Non‑enum source – a {@link ClassCastException} is expected.</li>
     *   <li>The {@code Converter} argument is ignored, even when it is non‑null or throws
     *       an exception if invoked.</li>
     * </ul>
     *
     * @param from          the object passed as the first argument to {@code enumToString}
     * @param converter     the {@link Converter} instance (may be {@code null})
     * @param expected      either the expected {@link String} result or the expected exception class
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expected={2}")
    @MethodSource("enumToStringProvider")
    void enumToStringVarious(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> StringConversions.enumToString(from, converter), () -> "Expected exception " + exClass.getSimpleName() + " for input: " + from);
        } else {
            // Expected a normal string result.
            String result = StringConversions.enumToString(from, converter);
            assertEquals(expected, result, () -> "Unexpected result for input: " + from);
        }
    }
}