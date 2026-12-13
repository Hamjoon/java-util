package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toLong_Test {

    /**
     * Converter instance – not used by the method but required for the signature.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not depend on the Converter instance.
        // Keeping it null is fine, but we could also create a default instance if needed.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to aid GC.
        converter = null;
    }

    private static Stream<Arguments> invalidFromProvider() {
        return Stream.of(Arguments.of("some string", "String (non‑AtomicBoolean)"), Arguments.of(new AtomicInteger(5), "AtomicInteger (different atomic type)"));
    }

    /**
     * Provides a set of valid {@link AtomicBoolean} values together with different
     * {@link Converter} arguments (null, a real instance, and a Mockito mock) and the
     * expected {@link Long} result.
     */
//     private static Stream<Arguments> validAtomicBooleanProvider() {
//         // A real Converter instance – the actual implementation is irrelevant for this test.
//         // uses the no‑arg constructor
//         Converter realConverter = new Converter();
//         // A Mockito mock – also ignored by the conversion logic.
//         Converter mockConverter = Mockito.mock(Converter.class);
//         return Stream.of(// true with null converter
//         Arguments.of(new AtomicBoolean(true), null, CommonValues.LONG_ONE), // false with a real Converter instance
//         Arguments.of(new AtomicBoolean(false), realConverter, CommonValues.LONG_ZERO), // true with a Mockito mock (still ignored)
//         Arguments.of(new AtomicBoolean(true), mockConverter, CommonValues.LONG_ONE), // false with a Mockito mock
//         Arguments.of(new AtomicBoolean(false), mockConverter, CommonValues.LONG_ZERO));
//     }

    @Test
    void toLong_whenAtomicBooleanTrue_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Long result = AtomicBooleanConversions.toLong(source, converter);
        // then
        assertEquals(CommonValues.LONG_ONE, result, "AtomicBoolean true should be converted to Long value 1");
    }

    @Test
    void toLong_whenAtomicBooleanFalse_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Long result = AtomicBooleanConversions.toLong(source, converter);
        // then
        assertEquals(CommonValues.LONG_ZERO, result, "AtomicBoolean false should be converted to Long value 0");
    }

    @Test
    void toLong_whenNullSource_throwsClassCastException() {
        // given
        // null will be cast to AtomicBoolean inside the method
        Object source = null;
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toLong(source, converter), "Passing null (or a non‑AtomicBoolean) should result in a ClassCastException");
    }

    /**
     * Valid conversions: true → 1L, false → 0L.
     * The {@code Converter} argument is exercised with {@code null},
     * a real instance, and a Mockito mock to prove it is ignored.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converter={1} => expected={2}")
    @MethodSource("validAtomicBooleanProvider")
    void toLong_validAtomicBoolean(AtomicBoolean from, Converter conv, Long expected) {
        // when
        Long result = AtomicBooleanConversions.toLong(from, conv);
        // then
        assertEquals(expected, result, () -> String.format("AtomicBoolean %s should be converted to %s", from.get(), expected));
    }

    @Test
    void toLong_whenNullSource_throwsNullPointerException() {
        // given
        // will be cast to AtomicBoolean inside the method
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toLong(source, converter), "Passing null as the source should result in a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] from={0} (type {1}) => ClassCastException")
    @MethodSource("invalidFromProvider")
    void toLong_invalidFrom_throwsClassCastException(Object from, String description) {
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toLong(from, converter), () -> "Providing a " + description + " should cause a ClassCastException");
    }
}