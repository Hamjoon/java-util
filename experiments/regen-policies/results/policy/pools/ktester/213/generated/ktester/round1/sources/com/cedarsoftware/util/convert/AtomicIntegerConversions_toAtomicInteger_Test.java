package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AtomicIntegerConversions_toAtomicInteger_Test {

    /**
     * The mock Converter is not used by the method under test, but it must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A Converter implementation whose convert method always throws.
     */
//     private static class ThrowingConverter extends Converter {

//         @Override
//         public Object convert(Object source) {
//             throw new RuntimeException("convert() should never be called");
//         }
    }

    /* -------------------------------------------------------------
     *  Valid conversions – parameterised over several integer values.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// from value, converter (may be null), description
        Arguments.of(new AtomicInteger(0), null, "zero value, null converter"), Arguments.of(new AtomicInteger(42), mock(Converter.class), "positive value, mock converter"), Arguments.of(new AtomicInteger(Integer.MIN_VALUE), null, "Integer.MIN_VALUE, null converter"), Arguments.of(new AtomicInteger(Integer.MAX_VALUE), null, "Integer.MAX_VALUE, null converter"));
    }

    /* -------------------------------------------------------------
     *  Invalid source types – expect ClassCastException.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of("some string", "String instance"), Arguments.of(Integer.valueOf(10), "Boxed Integer instance"));
    }

    @Test
    void toAtomicInteger_returnsNewAtomicIntegerWithSameValue() {
        // given
        AtomicInteger original = new AtomicInteger(42);
        // the method expects an Object
        Object from = original;
        // when
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(from, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(original.intValue(), result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(original, result, "Result should be a new instance, not the original object");
    }

    @Test
    void toAtomicInteger_throwsClassCastException_whenSourceIsNotAtomicInteger() {
        // given
        Object notAnAtomicInteger = "not an atomic integer";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(notAnAtomicInteger, mockConverter), "Method should throw ClassCastException when the source object is not an AtomicInteger");
    }

    /* -------------------------------------------------------------
     *  Null source – the cast occurs before any null‑check, so NPE is expected.
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_throwsNullPointerException_whenSourceIsNull() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicIntegerConversions.toAtomicInteger(from, mockConverter), "Method should throw NullPointerException when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] Invalid source: {1}")
    @MethodSource("invalidSourceProvider")
    void toAtomicInteger_throwsClassCastException_whenSourceIsInvalid(Object invalidSource, String description) {
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(invalidSource, mockConverter), "Method should throw ClassCastException for invalid source type: " + description);
    }

    @Test
    void toAtomicInteger_ignoresThrowingConverter_andReturnsCorrectValue() {
        // given
        AtomicInteger source = new AtomicInteger(123);
        Converter throwingConverter = mock(Converter.class);
        // make the mock throw if its convert method is ever called
        doThrow(new RuntimeException("convert() should never be called")).when(throwingConverter).convert(any(), any());
        // when
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(123, result.intValue(), "Result must contain the same int value as the source even when converter throws");
        assertNotSame(source, result);
    }

    @Test
    void toAtomicInteger_doesNotInvokeProvidedConverter() {
        // given
        AtomicInteger source = new AtomicInteger(-7);
        // mockConverter is already injected by MockitoExtension
        // when
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(source, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(-7, result.intValue(), "Result must contain the same int value as the source");
        assertNotSame(source, result);
        // Verify that the mock converter was never interacted with.
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  Existing tests from the original scaffold (kept for completeness).
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_returnsNewAtomicIntegerWithSameValue_originalTest() {
        // given
        AtomicInteger original = new AtomicInteger(42);
        // the method expects an Object
        Object from = original;
        // when
        AtomicInteger result = AtomicIntegerConversions.toAtomicInteger(from, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(original.intValue(), result.intValue(), "Result should contain the same int value as the source");
        assertNotSame(original, result, "Result should be a new instance, not the original object");
    }

    @Test
    void toAtomicInteger_throwsClassCastException_whenSourceIsNotAtomicInteger_originalTest() {
        // given
        Object notAnAtomicInteger = "not an atomic integer";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicIntegerConversions.toAtomicInteger(notAnAtomicInteger, mockConverter), "Method should throw ClassCastException when the source object is not an AtomicInteger");
    }
}