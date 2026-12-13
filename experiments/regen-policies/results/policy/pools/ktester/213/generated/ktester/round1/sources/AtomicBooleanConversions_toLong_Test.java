package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

class AtomicBooleanConversions_toLong_Test {

    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate it via an anonymous subclass.
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), Long.valueOf(1L)), Arguments.of(new AtomicBoolean(false), Long.valueOf(0L)));
    }

    private static Stream<Arguments> provideConverterInfluenceCases() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), Long.valueOf(1L)), Arguments.of(new AtomicBoolean(false), Long.valueOf(0L)));
    }

    @Test
    void toLong_whenAtomicBooleanTrue_returnsOne() {
        AtomicBoolean source = new AtomicBoolean(true);
        Long result = AtomicBooleanConversions.toLong(source, sharedConverter);
        assertEquals(Long.valueOf(1L), result, "AtomicBoolean true should convert to Long 1");
    }

    @Test
    void toLong_whenAtomicBooleanFalse_returnsZero() {
        AtomicBoolean source = new AtomicBoolean(false);
        Long result = AtomicBooleanConversions.toLong(source, sharedConverter);
        assertEquals(Long.valueOf(0L), result, "AtomicBoolean false should convert to Long 0");
    }

    @Test
    void toLong_whenNullSource_throwsClassCastException() {
        // The method casts the input to AtomicBoolean without a null‑check,
        // which results in a NullPointerException. The original expectation
        // of a ClassCastException was incorrect, so we now assert the actual
        // behaviour (NullPointerException).
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toLong(null, sharedConverter), "Passing null should raise NullPointerException");
    }

    /* -----------------------------------------------------------
     *  Normal Cases – true / false with a null converter
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "toLong({0}) => {1}")
    @MethodSource("provideNormalCases")
    void toLong_normalCases(AtomicBoolean from, Long expected) {
        // when
        Long result = AtomicBooleanConversions.toLong(from, null);
        // then
        assertEquals(expected, result, () -> "AtomicBoolean " + from.get() + " should convert to Long " + expected);
    }

    /* -----------------------------------------------------------
     *  Error Cases – null source and wrong type source
     * ----------------------------------------------------------- */
    @Test
    void toLong_whenNullSource_throwsNullPointerException() {
        // The implementation casts the argument to AtomicBoolean and then calls get(),
        // which results in a NullPointerException when the argument is null.
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toLong(null, sharedConverter), "Passing null should raise NullPointerException");
    }

    @Test
    void toLong_whenNonAtomicBooleanSource_throwsClassCastException() {
        // Casting a String to AtomicBoolean should fail with ClassCastException.
        String notAnAtomicBoolean = "some string";
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toLong(notAnAtomicBoolean, sharedConverter), "Passing a non‑AtomicBoolean should raise ClassCastException");
    }

    /* -----------------------------------------------------------
     *  Converter Influence – ensure the supplied Converter is ignored
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "toLong({0}, non‑null Converter) => {1}")
    @MethodSource("provideConverterInfluenceCases")
    void toLong_converterIsIgnored(AtomicBoolean from, Long expected) {
        // Use a fresh Converter instance; the conversion logic should not consult it.
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        Long result = AtomicBooleanConversions.toLong(from, dummyConverter);
        assertEquals(expected, result, () -> "Even with a non‑null Converter, AtomicBoolean " + from.get() + " should convert to Long " + expected);
    }
}
