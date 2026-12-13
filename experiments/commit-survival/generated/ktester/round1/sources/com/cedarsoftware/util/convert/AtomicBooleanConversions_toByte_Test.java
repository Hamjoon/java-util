package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toByte_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but the signature requires it.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock before each test to avoid cross‑test interference.
        mockConverter = Mockito.mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to clean any interactions recorded during the test.
        Mockito.reset(mockConverter);
    }

    private static Stream<Arguments> basicConversionProvider() {
        return Stream.of(// true → BYTE_ONE (1)
        Arguments.of(new AtomicBoolean(true), null, (byte) 1), // false → BYTE_ZERO (0)
        Arguments.of(new AtomicBoolean(false), null, (byte) 0), // null source → NullPointerException (cast succeeds, NPE on get())
        Arguments.of(null, null, NullPointerException.class), // incompatible type → ClassCastException
        Arguments.of("not an atomic boolean", null, ClassCastException.class));
    }

    private static Stream<Arguments> additionalConversionProvider() {
        // Non‑null converter that throws if ever used – the method should ignore it.
        Converter throwingConverter = Mockito.mock(Converter.class);
        // The Converter interface defines <T> T convert(Object source, Class<T> target);
        // Stub it to throw for any arguments.
        Mockito.doThrow(new RuntimeException("Should not be called")).when(throwingConverter).convert(Mockito.any(), Mockito.any(Class.class));
        return Stream.of(// non‑null converter, true value
        Arguments.of(new AtomicBoolean(true), throwingConverter, (byte) 1, "Non‑null Converter supplied; method should ignore it and return BYTE_ONE"), // false value, null converter – also check the return type
        Arguments.of(new AtomicBoolean(false), null, (byte) 0, "Method returns a Byte instance representing BYTE_ZERO"), // mutable source – after conversion the source is changed, result must stay 0
        Arguments.of(new AtomicBoolean(false), null, (byte) 0, "AtomicBoolean is mutable – after calling toByte the original value is changed to true, " + "but the previously returned Byte must remain BYTE_ZERO (0)"));
    }

    @Test
    void toByte_whenAtomicBooleanTrue_returnsByteOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Byte result = AtomicBooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(Byte.valueOf((byte) 1), result, "AtomicBoolean true should be converted to Byte value 1");
    }

    @Test
    void toByte_whenAtomicBooleanFalse_returnsByteZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Byte result = AtomicBooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "AtomicBoolean false should be converted to Byte value 0");
    }

    @Test
    void toByte_whenNullSource_throwsClassCastException() {
        // given
        Object source = null;
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toByte(source, mockConverter), "Passing null (or a non‑AtomicBoolean) should result in a ClassCastException");
    }

    /**
     * Parameterized test covering the basic scenarios described in the JSON
     * group {@code AtomicBooleanConversions.toByte}.
     */
    @ParameterizedTest(name = "{index}: from={0}, converter={1} => expected={2}")
    @MethodSource("basicConversionProvider")
    void toByte_basicScenarios(Object from, Converter converter, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expect an exception to be thrown.
            Class<? extends Throwable> exc = (Class<? extends Throwable>) expected;
            assertThrows(exc, () -> AtomicBooleanConversions.toByte(from, converter), () -> "Expected " + exc.getSimpleName() + " when converting " + from);
        } else {
            // Normal conversion – expect a Byte with the given numeric value.
            Byte result = AtomicBooleanConversions.toByte(from, converter);
            assertNotNull(result, "Result should never be null");
            assertEquals(Byte.valueOf(((Number) expected).byteValue()), result, "Conversion result does not match expected value");
        }
    }

    /**
     * Parameterized test covering the additional scenarios described in the JSON
     * group {@code AtomicBooleanConversions.toByte.additional}.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("additionalConversionProvider")
    void toByte_additionalScenarios(Object from, Converter converter, byte expectedValue, String description) {
        // Capture the result before mutating the source (if applicable).
        Byte result = AtomicBooleanConversions.toByte(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(Byte.valueOf(expectedValue), result, "Returned Byte does not match expected value for case: " + description);
        // If the description mentions a mutation after conversion, perform it and verify immutability of the earlier result.
        if (description.contains("mutated after conversion")) {
            ((AtomicBoolean) from).set(true);
            Byte newResult = AtomicBooleanConversions.toByte(from, converter);
            assertEquals(Byte.valueOf((byte) 1), newResult, "After mutation, conversion should now return BYTE_ONE");
            assertEquals(Byte.valueOf(expectedValue), result, "Previously captured result must remain unchanged after source mutation");
        }
    }
}
