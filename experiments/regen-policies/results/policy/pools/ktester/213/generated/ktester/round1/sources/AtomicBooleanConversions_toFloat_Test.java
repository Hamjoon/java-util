package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toFloat_Test {

    private static Converter converter;

    /* --------------------------------------------------------------------- */
    private static final class ArgumentsHolder {

        final AtomicBoolean from;

        final Converter converter;

        final Float expected;

        ArgumentsHolder(AtomicBoolean from, Converter converter, Float expected) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "AtomicBoolean(" + from.get() + "), converter=" + (converter == null ? "null" : converter.getClass().getSimpleName());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter is not used by the method under test, but a non‑null instance is required.
        // Since ConverterOptions is abstract we provide a Mockito mock.
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        converter = new Converter(mockOptions);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Cleanup static resources if any.
        converter = null;
    }

    /**
     * Parameter source for true/false values combined with different
     * converter instances (null, real, and a dummy that does nothing).
     */
    private static Stream<ArgumentsHolder> trueFalseProvider() {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Converter realConverter = new Converter(mockOptions);
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), null, CommonValues.FLOAT_ONE), new ArgumentsHolder(new AtomicBoolean(false), null, CommonValues.FLOAT_ZERO), new ArgumentsHolder(new AtomicBoolean(true), realConverter, CommonValues.FLOAT_ONE), new ArgumentsHolder(new AtomicBoolean(false), realConverter, CommonValues.FLOAT_ZERO));
    }

    @Test
    void toFloat_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        // then
        assertEquals(CommonValues.FLOAT_ONE, result, "Conversion of AtomicBoolean(true) should yield Float 1.0");
    }

    @Test
    void toFloat_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Float result = AtomicBooleanConversions.toFloat(source, converter);
        // then
        assertEquals(CommonValues.FLOAT_ZERO, result, "Conversion of AtomicBoolean(false) should yield Float 0.0");
    }

    @Test
    void toFloat_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomicBoolean = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toFloat(notAtomicBoolean, converter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("trueFalseProvider")
    void toFloat_returnsCorrectFloatRegardlessOfConverter(ArgumentsHolder holder) {
        // when
        Float result = AtomicBooleanConversions.toFloat(holder.from, holder.converter);
        // then
        assertEquals(holder.expected, result, () -> "Expected " + holder.expected + " for AtomicBoolean(" + ((AtomicBoolean) holder.from).get() + ")");
    }

    /**
     * Verify that a {@code null} source argument causes a {@link NullPointerException}
     * because the implementation casts then dereferences the reference.
     */
    @Test
    void toFloat_throwsNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toFloat(null, null), "Passing null for 'from' should raise NullPointerException");
    }

    /**
     * Ensure that a {@link Converter} that throws on any method call is never used.
     * We achieve this by creating a Mockito mock with a default answer that throws.
     */
    @Test
    void toFloat_ignoresThrowingConverter_true() {
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        // No exception should be thrown despite the converter being hostile.
        Float result = AtomicBooleanConversions.toFloat(new AtomicBoolean(true), throwingConverter);
        assertEquals(CommonValues.FLOAT_ONE, result, "Method must return Float.ONE even when a throwing Converter is supplied");
    }

    @Test
    void toFloat_ignoresThrowingConverter_false() {
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        Float result = AtomicBooleanConversions.toFloat(new AtomicBoolean(false), throwingConverter);
        assertEquals(CommonValues.FLOAT_ZERO, result, "Method must return Float.ZERO even when a throwing Converter is supplied");
    }

    /**
     * The conversion must be read‑only – the original {@link AtomicBoolean}
     * should retain its value after the call.
     */
    @Test
    void toFloat_doesNotMutateAtomicBoolean_true() {
        AtomicBoolean source = new AtomicBoolean(true);
        Float result = AtomicBooleanConversions.toFloat(source, null);
        assertEquals(CommonValues.FLOAT_ONE, result);
        assertTrue(source.get(), "AtomicBoolean should remain true after conversion");
    }

    @Test
    void toFloat_doesNotMutateAtomicBoolean_false() {
        AtomicBoolean source = new AtomicBoolean(false);
        Float result = AtomicBooleanConversions.toFloat(source, null);
        assertEquals(CommonValues.FLOAT_ZERO, result);
        assertFalse(source.get(), "AtomicBoolean should remain false after conversion");
    }
}
