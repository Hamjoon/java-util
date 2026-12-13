package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toByteZero_Test {

    /**
     * A real {@link Converter} instance that can be reused across tests.
     */
    private static Converter sharedConverter;

    /**
     * A mock {@link Converter} used for tests that want to verify the method does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter with default options.
        // The Converter class requires a ConverterOptions instance.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to guarantee a clean interaction history.
        Mockito.reset(mockConverter);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nullify the shared converter to aid garbage collection.
        sharedConverter = null;
    }

    /**
     * Provides arguments for {@link #toByteZero_parameterised(Object, Converter, boolean)}.
     *
     * The third argument indicates whether the supplied {@link Converter}
     * is a mock (true) or a real instance (false). When a mock is used we
     * assert that there are no interactions after the call.
     */
    private static Stream<Arguments> toByteZeroProvider() {
        // a dummy real converter – reuse the shared instance
        Converter realConverter = sharedConverter;
        // custom object for the “arbitrary custom object” case
        Object customObject = new Object();
        return Stream.of(// Both arguments null
        Arguments.of(null, null, false), // from = Integer 123, converter null
        Arguments.of(Integer.valueOf(123), null, false), // from = String, converter dummy (real)
        Arguments.of("any string", realConverter, false), // from = null, converter dummy (real)
        Arguments.of(null, realConverter, false), // from = Byte(5), converter dummy (real)
        Arguments.of(Byte.valueOf((byte) 5), realConverter, false), // from = Double(3.14), converter null
        Arguments.of(Double.valueOf(3.14), null, false), // from = Boolean true, converter dummy (real)
        Arguments.of(Boolean.TRUE, realConverter, false), // from = custom object, converter dummy (real)
        Arguments.of(customObject, realConverter, false));
    }

    @Test
    void toByteZero_returnsZeroByte_whenFromIsNull_usingRealConverter() {
        Byte result = NumberConversions.toByteZero(null, sharedConverter);
        assertNotNull(result, "Result should never be null");
        assertEquals(Byte.valueOf((byte) 0), result, "Expected BYTE_ZERO (0)");
    }

    @Test
    void toByteZero_returnsZeroByte_whenFromIsInteger_usingRealConverter() {
        Byte result = NumberConversions.toByteZero(Integer.valueOf(42), sharedConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    void toByteZero_returnsZeroByte_whenFromIsString_usingRealConverter() {
        Byte result = NumberConversions.toByteZero("123", sharedConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
    }

    @Test
    void toByteZero_returnsZeroByte_whenFromIsNull_usingMockConverter() {
        Byte result = NumberConversions.toByteZero(null, mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
        // Verify that the method does not interact with the mock at all.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toByteZero_returnsZeroByte_whenFromIsNonNull_usingMockConverter() {
        Byte result = NumberConversions.toByteZero("any", mockConverter);
        assertEquals(Byte.valueOf((byte) 0), result);
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("toByteZeroProvider")
    void toByteZero_parameterised(Object from, Converter converter, boolean expectMock) {
        // If the test case expects a mock, replace the supplied converter with the mock instance.
        Converter usedConverter = expectMock ? mockConverter : converter;
        Byte result = NumberConversions.toByteZero(from, usedConverter);
        assertNotNull(result, "Result must never be null");
        assertEquals(Byte.valueOf((byte) 0), result, "Method must always return BYTE_ZERO");
        // When a mock is used we must ensure the method never touches it.
        if (expectMock) {
            verifyNoInteractions(mockConverter);
        }
    }
}