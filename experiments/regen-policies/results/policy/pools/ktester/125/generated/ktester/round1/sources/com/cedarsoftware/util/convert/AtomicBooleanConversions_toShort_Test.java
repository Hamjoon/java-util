package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toShort_Test {

    /**
     * Shared Converter instance used by the tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by the tests that do not need a special one.
     */
    private static Converter sharedConverter;

    /**
     * A minimal {@link Converter} that does nothing special.
     * It exists solely to verify that the {@code toShort} method truly ignores the converter.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A {@link Converter} whose conversion methods deliberately throw an exception.
     * The {@code toShort} implementation never calls any method on the converter,
     * so no exception should be observed.
     */
//     private static class ExceptionThrowingConverter extends Converter {

        ExceptionThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object source, Class<?> target) {
//             throw new RuntimeException("This converter should never be invoked");
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The conversion logic does not depend on the Converter, so a simple mock is enough.
        converter = mock(Converter.class);
        sharedConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
        sharedConverter = null;
    }

    private static Stream<Arguments> normalFlowProvider() {
        return Stream.of(// true with a null converter (verify no NPE)
        Arguments.of(new AtomicBoolean(true), null, CommonValues.SHORT_ONE), // false with a non‑null (mock) converter
        Arguments.of(new AtomicBoolean(false), mock(Converter.class), CommonValues.SHORT_ZERO));
    }

    @Test
    void toShort_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Short result = AtomicBooleanConversions.toShort(source, converter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "Expected Short value of 1 when AtomicBoolean is true");
    }

    @Test
    void toShort_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Short result = AtomicBooleanConversions.toShort(source, converter);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "Expected Short value of 0 when AtomicBoolean is false");
    }

    @Test
    void toShort_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toShort(notAtomic, converter), "Expected ClassCastException when source is not an AtomicBoolean");
    }

    @Test
    void toShort_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toShort(nullSource, converter), "Expected NullPointerException when source is null");
    }

    /* -------------------------------------------------------------
     *  Group: "toShort conversion - normal flow"
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} => expected={2}")
    @MethodSource("normalFlowProvider")
    void toShort_normalFlow(AtomicBoolean from, Converter converter, Short expected) {
        // when
        Short result = AtomicBooleanConversions.toShort(from, converter);
        // then
        assertEquals(expected, result, () -> "Expected " + expected + " for AtomicBoolean value " + from.get());
    }

    /* -------------------------------------------------------------
     *  Group: "toShort conversion - true with custom converter"
     * ------------------------------------------------------------- */
    @Test
    void toShort_trueWithExceptionThrowingConverter() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter exceptionConverter = mock(Converter.class);
        when(exceptionConverter.convert(any(), any())).thenThrow(new RuntimeException("This converter should never be invoked"));
        // when
        Short result = AtomicBooleanConversions.toShort(source, exceptionConverter);
        // then
        assertEquals(CommonValues.SHORT_ONE, result, "AtomicBoolean true should be converted to SHORT_ONE even when the supplied converter would throw.");
    }

    /* -------------------------------------------------------------
     *  Group: "toShort conversion - false with null converter"
     * ------------------------------------------------------------- */
    @Test
    void toShort_falseWithNullConverter() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Short result = AtomicBooleanConversions.toShort(source, null);
        // then
        assertEquals(CommonValues.SHORT_ZERO, result, "AtomicBoolean false should be converted to SHORT_ZERO when converter is null.");
    }

    /* -------------------------------------------------------------
     *  Group: "toShort conversion - null from"
     * ------------------------------------------------------------- */
    @Test
    void toShort_nullFrom_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toShort(nullSource, sharedConverter), "Passing a null 'from' argument must result in NullPointerException.");
    }

    /* -------------------------------------------------------------
     *  Group: "toShort conversion - non‑AtomicBoolean input"
     * ------------------------------------------------------------- */
    @Test
    void toShort_nonAtomicBooleanInput_throwsClassCastException() {
        // given
        Object notAtomic = "some string";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toShort(notAtomic, sharedConverter), "Providing a non‑AtomicBoolean should cause a ClassCastException.");
    }
}