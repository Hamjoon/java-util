package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class BooleanConversions_toByte_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for the @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session to avoid memory leaks
        if (mocks != null) {
            mocks.close();
        }
    }

    static Stream<Arguments> normalConversionsProvider() {
        return Stream.of(// true with a null converter
        Arguments.of(Boolean.TRUE, null, Byte.valueOf((byte) 1)), // false with a null converter
        Arguments.of(Boolean.FALSE, null, Byte.valueOf((byte) 0)), // true with a non‑null (mock) converter – the method must ignore it
        Arguments.of(Boolean.TRUE, Mockito.mock(Converter.class), Byte.valueOf((byte) 1)));
    }

    static Stream<Arguments> nullSourceProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class), Arguments.of(null, Mockito.mock(Converter.class), NullPointerException.class));
    }

    static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(// String cannot be cast to Boolean
        Arguments.of("true", null, ClassCastException.class), // Integer cannot be cast to Boolean
        Arguments.of(1, Mockito.mock(Converter.class), ClassCastException.class));
    }

    static Stream<Arguments> converterSideEffectsProvider() {
        // A mock that throws on *any* method invocation – this simulates a
        // Converter whose convert(...) method would raise an exception.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should never be called");
        });
        return Stream.of(Arguments.of(Boolean.TRUE, throwingConverter, Byte.valueOf((byte) 1)), Arguments.of(Boolean.FALSE, throwingConverter, Byte.valueOf((byte) 0)));
    }

    @Test
    void toByte_whenTrue_returnsOne() {
        // given
        Boolean source = Boolean.TRUE;
        // when
        Byte result = BooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(Byte.valueOf((byte) 1), result, "Boolean true should be converted to Byte value 1");
    }

    @Test
    void toByte_whenFalse_returnsZero() {
        // given
        Boolean source = Boolean.FALSE;
        // when
        Byte result = BooleanConversions.toByte(source, mockConverter);
        // then
        assertEquals(Byte.valueOf((byte) 0), result, "Boolean false should be converted to Byte value 0");
    }

    @Test
    void toByte_whenNull_throwsNullPointerException() {
        // given
        Object source = null;
        // then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toByte(source, mockConverter), "Passing null should result in NullPointerException due to unboxing");
    }

    /**
     * Covers the three normal‑conversion cases described in the JSON:
     *   1. true  + null converter → 1
     *   2. false + null converter → 0
     *   3. true  + a non‑null mock converter → 1
     */
    @ParameterizedTest(name = "toByte_normalConversions: from={0}, converter={1}")
    @MethodSource("normalConversionsProvider")
    void toByte_normalConversions(Object from, Converter converter, Byte expected) {
        // when
        Byte result = BooleanConversions.toByte(from, converter);
        // then
        assertEquals(expected, result, () -> "Expected conversion of " + from + " to produce byte " + expected);
    }

    @ParameterizedTest(name = "toByte_nullSource: converter={1}")
    @MethodSource("nullSourceProvider")
    void toByte_nullSource(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> BooleanConversions.toByte(from, converter), "Passing a null source should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "toByte_invalidSource: from={0}")
    @MethodSource("invalidSourceProvider")
    void toByte_invalidSource(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // then
        assertThrows(expectedException, () -> BooleanConversions.toByte(from, converter), "Casting a non‑Boolean source should throw " + expectedException.getSimpleName());
    }

    @ParameterizedTest(name = "toByte_converterSideEffectsIgnored: from={0}")
    @MethodSource("converterSideEffectsProvider")
    void toByte_converterSideEffectsIgnored(Object from, Converter converter, Byte expected) {
        // when
        Byte result = BooleanConversions.toByte(from, converter);
        // then
        assertEquals(expected, result, () -> "Even when the supplied Converter throws, the method must return " + expected);
    }
}
