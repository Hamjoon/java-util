package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toFloat_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    // for manual @Mock initialization (JUnit 5)
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields (required when not using the MockitoExtension's
        // automatic injection for JUnit 5, but kept for completeness).
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    private Stream<Arguments> validCharacterInputs() {
        return Stream.of(// Character 'A' (Unicode 65) with a null converter
        Arguments.of(Character.valueOf('A'), false, 65.0f), // Null character '\u0000' (code point 0) with a null converter
        Arguments.of(Character.valueOf('\u0000'), false, 0.0f), // Maximum char value '\uFFFF' (code point 65535) with a null converter
        Arguments.of(Character.valueOf('\uFFFF'), false, 65535.0f), // Character 'z' (Unicode 122) with a non‑null (mock) converter
        Arguments.of(Character.valueOf('z'), true, 122.0f));
    }

    private Stream<Arguments> invalidInputs() {
        return Stream.of(// Null source object – unboxing a null Character throws NPE
        Arguments.of(null, false, NullPointerException.class), // String source – cannot cast to char
        Arguments.of("string", false, ClassCastException.class), // Integer source – cannot cast to char
        Arguments.of(Integer.valueOf(123), false, ClassCastException.class), // Boolean source – cannot cast to char
        Arguments.of(Boolean.TRUE, false, ClassCastException.class));
    }

    @Test
    void toFloat_WithCharacter_ReturnsCharAsFloat() {
        // given
        // Unicode 65
        Character input = 'A';
        // when
        float result = CharacterConversions.toFloat(input, mockConverter);
        // then
        assertEquals(65.0f, result, 0.00001f, "The float value should equal the Unicode code point of the character.");
    }

    @Test
    void toFloat_WithCharPrimitiveBoxed_ReturnsCharAsFloat() {
        // given
        // Unicode 122
        Object input = Character.valueOf('z');
        // when
        float result = CharacterConversions.toFloat(input, mockConverter);
        // then
        assertEquals(122.0f, result, 0.00001f);
    }

    @Test
    void toFloat_WithNull_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toFloat(input, mockConverter), "Casting null to a primitive char should throw NPE.");
    }

    @Test
    void toFloat_WithNonCharacter_ThrowsClassCastException() {
        // given
        Object input = Integer.valueOf(123);
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toFloat(input, mockConverter), "Casting a non‑character object to char should throw ClassCastException.");
    }

    @Test
    void toFloat_IgnoresConverterArgument() {
        // given
        Character input = 'c';
        // when
        float result = CharacterConversions.toFloat(input, mockConverter);
        // then
        assertEquals(99.0f, result, 0.00001f);
        // No interaction with the mock should have occurred.
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Valid character inputs – the method should return the Unicode
     *  code point of the character as a float.  The converter argument
     *  is ignored; we test both a null converter and a mock converter.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} useMock={1} => expected={2}")
    @MethodSource("validCharacterInputs")
    void toFloat_ValidCharacterInputs(Object from, boolean useMock, float expected) {
        // Arrange: decide which converter instance to pass
        Converter converter = useMock ? mockConverter : null;
        // Act
        float result = CharacterConversions.toFloat(from, converter);
        // Assert
        assertEquals(expected, result, 0.00001f, () -> "Expected the float representation of the character's code point.");
        // The method must not interact with the converter, even when it is a mock.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }

    /* -------------------------------------------------------------
     *  Invalid inputs – the method should throw the appropriate
     *  exception.  Again, the converter argument is ignored.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} useMock={1} => throws={2}")
    @MethodSource("invalidInputs")
    void toFloat_InvalidInputs(Object from, boolean useMock, Class<? extends Throwable> expectedException) {
        // Arrange
        Converter converter = useMock ? mockConverter : null;
        // Act & Assert
        assertThrows(expectedException, () -> CharacterConversions.toFloat(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
        // No interaction with the converter should have occurred.
        if (converter != null) {
            verifyNoInteractions(converter);
        }
    }
}
