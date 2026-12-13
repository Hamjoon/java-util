package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toByte_Test {

    /**
     * A mock {@link Converter} – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A mock that throws on any method call – used to ensure the method never touches the converter.
     */
    private static Converter throwingConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a throwing mock once for all tests.
        throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects {@code mockConverter} automatically.
        // Reset interactions before each test to keep verification clean.
        clearInvocations(mockConverter);
    }

    /**
     * Provides a stream of arguments:
     * <ul>
     *   <li>the Boolean input (true / false)</li>
     *   <li>the Converter to pass (null, mock, throwing mock)</li>
     *   <li>the expected Byte result (BYTE_ONE / BYTE_ZERO)</li>
     *   <li>a description for readability in the test name</li>
     * </ul>
     */
    private static Stream<Arguments> conversionProvider() {
        return Stream.of(// Null converter cases
        Arguments.of(Boolean.TRUE, null, CommonValues.BYTE_ONE, "true + null converter"), Arguments.of(Boolean.FALSE, null, CommonValues.BYTE_ZERO, "false + null converter"), // Regular mock converter – should stay untouched
        Arguments.of(Boolean.TRUE, mock(Converter.class), CommonValues.BYTE_ONE, "true + mock converter"), Arguments.of(Boolean.FALSE, mock(Converter.class), CommonValues.BYTE_ZERO, "false + mock converter"), // Throwing converter – any interaction would cause a RuntimeException
        Arguments.of(Boolean.TRUE, throwingConverter, CommonValues.BYTE_ONE, "true + throwing converter"), Arguments.of(Boolean.FALSE, throwingConverter, CommonValues.BYTE_ZERO, "false + throwing converter"));
    }

    @Test
    void toByte_whenTrue_returnsByteOne() {
        // GIVEN
        Boolean input = Boolean.TRUE;
        // WHEN
        Byte result = BooleanConversions.toByte(input, mockConverter);
        // THEN
        assertEquals(CommonValues.BYTE_ONE, result, "toByte should return BYTE_ONE for Boolean.TRUE");
    }

    @Test
    void toByte_whenFalse_returnsByteZero() {
        // GIVEN
        Boolean input = Boolean.FALSE;
        // WHEN
        Byte result = BooleanConversions.toByte(input, mockConverter);
        // THEN
        assertEquals(CommonValues.BYTE_ZERO, result, "toByte should return BYTE_ZERO for Boolean.FALSE");
    }

    @Test
    void toByte_whenNull_throwsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toByte(input, mockConverter), "toByte should throw NPE when the source object is null");
    }

    @Test
    void toByte_whenNotBoolean_throwsClassCastException() {
        // GIVEN
        Object input = "not a boolean";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toByte(input, mockConverter), "toByte should throw ClassCastException for non‑Boolean input");
    }

    @ParameterizedTest(name = "toByte({0}) with {3} returns expected Byte")
    @MethodSource("conversionProvider")
    // placeholder for JUnit's type inference; not used
    void // placeholder for JUnit's type inference; not used
    toByte_variousInputs_returnsExpected(// placeholder for JUnit's type inference; not used
    Byte ignored, Object from, Converter converter, Byte expected, String description) {
        // The method signature above is intentionally verbose for readability.
        // JUnit will populate the parameters from the stream; we only need `from`,
        // `converter`, `expected`, and a description for the test name.
        // WHEN
        Byte result = BooleanConversions.toByte(from, converter);
        // THEN
        assertEquals(expected, result, () -> "Expected " + expected + " for input " + from + " with " + description);
        // Verify that the converter (if not null) was never interacted with.
        if (converter != null) {
            // For the regular mock we created inside the provider we need to verify zero interactions.
            // For the throwingConverter we also verify no interactions (any call would have thrown already).
            verifyNoInteractions(converter);
        }
    }

    @Test
    void toByte_withMockConverter_doesNotInteract() {
        // GIVEN
        Boolean input = Boolean.TRUE;
        // WHEN
        Byte result = BooleanConversions.toByte(input, mockConverter);
        // THEN
        assertEquals(CommonValues.BYTE_ONE, result, "toByte should return BYTE_ONE for Boolean.TRUE even when a mock Converter is supplied");
        // Ensure the mock was never touched.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toByte_withThrowingConverter_completesSuccessfully() {
        // GIVEN
        Boolean input = Boolean.FALSE;
        // WHEN
        Byte result = BooleanConversions.toByte(input, throwingConverter);
        // THEN
        assertEquals(CommonValues.BYTE_ZERO, result, "toByte should return BYTE_ZERO for Boolean.FALSE even when a throwing Converter is supplied");
        // No interaction verification needed – any call would have thrown already.
    }
}
