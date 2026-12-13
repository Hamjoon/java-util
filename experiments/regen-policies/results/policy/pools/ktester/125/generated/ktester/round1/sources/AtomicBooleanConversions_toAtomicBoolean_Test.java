package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Supplier;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicBoolean_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    /**
     * The {@link Converter} is not used by the method but must be supplied.
     */
    @Mock
    private Converter // injected by Mockito
    mockConverter;

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideValidAtomicBooleanInputs() {
        return Stream.of(// from = true, converter = null
        arguments(new AtomicBoolean(true), (Supplier<Converter>) () -> null, true), // from = false, converter = mock (created lazily in the test)
        arguments(new AtomicBoolean(false), (Supplier<Converter>) () -> {
            // The mock will be injected by Mockito into the test instance,
            // but we can also create a fresh mock here – the method ignores it.
            return org.mockito.Mockito.mock(Converter.class);
        }, false), // from = true, converter = mock supplied by the test class field
        arguments(new AtomicBoolean(true), (Supplier<Converter>) () -> {
            // Use the field mockConverter via reflection; easier is to create a new mock.
            return org.mockito.Mockito.mock(Converter.class);
        }, true));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideInvalidAtomicBooleanInputs() {
        return Stream.of(// null source -> NullPointerException (cast succeeds, b.get() dereferences null)
        arguments(null, (Supplier<Converter>) () -> null, NullPointerException.class), // Wrong type (Boolean) -> ClassCastException during cast
        arguments(Boolean.TRUE, (Supplier<Converter>) () -> null, ClassCastException.class), // Wrong type (String) -> ClassCastException
        arguments("not a boolean", (Supplier<Converter>) () -> org.mockito.Mockito.mock(Converter.class), ClassCastException.class));
    }

    @Test
    void toAtomicBoolean_copiesTrueValue_andReturnsNewInstance() {
        // given
        AtomicBoolean original = new AtomicBoolean(true);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, converter);
        // then
        assertNotNull(result);
        assertNotSame(original, result, "Result should be a different instance");
        assertEquals(original.get(), result.get(), "Boolean value should be preserved");
    }

    @Test
    void toAtomicBoolean_copiesFalseValue_andReturnsNewInstance() {
        // given
        AtomicBoolean original = new AtomicBoolean(false);
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(original, converter);
        // then
        assertNotNull(result);
        assertNotSame(original, result, "Result should be a different instance");
        assertEquals(original.get(), result.get(), "Boolean value should be preserved");
    }

    @Test
    void toAtomicBoolean_nullInput_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicBoolean(nullObj, converter));
    }

    @Test
    void toAtomicBoolean_wrongType_throwsClassCastException() {
        // given
        Object notAnAtomicBoolean = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicBoolean(notAnAtomicBoolean, converter));
    }

    /* -------------------------------------------------------------
     *  Successful conversions – a new AtomicBoolean instance is
     *  returned with the same boolean value as the source.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("provideValidAtomicBooleanInputs")
    void toAtomicBoolean_returnsNewInstance(Object from, Supplier<Converter> converterSupplier, boolean expectedValue) {
        // given
        // may be null or a mock
        Converter converter = converterSupplier.get();
        // when
        AtomicBoolean result = AtomicBooleanConversions.toAtomicBoolean(from, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof AtomicBoolean, "Result must be an AtomicBoolean");
        assertNotSame(from, result, "Result should be a different instance from the input");
        assertEquals(expectedValue, result.get(), "The boolean value of the result must match the source");
    }

    /* -------------------------------------------------------------
     *  Invalid inputs – the method should throw the expected exception.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1}, expects={2}")
    @MethodSource("provideInvalidAtomicBooleanInputs")
    void toAtomicBoolean_invalidInputs(Object from, Supplier<Converter> converterSupplier, Class<? extends Throwable> expectedException) {
        // given
        // may be null
        Converter converter = converterSupplier.get();
        // when / then
        assertThrows(expectedException, () -> AtomicBooleanConversions.toAtomicBoolean(from, converter), "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}
