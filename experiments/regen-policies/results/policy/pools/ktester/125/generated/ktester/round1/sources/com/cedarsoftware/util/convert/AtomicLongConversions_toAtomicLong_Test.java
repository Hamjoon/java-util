package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AtomicLongConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(Arguments.of(new AtomicLong(0L), 0L), Arguments.of(new AtomicLong(123456789L), 123456789L), Arguments.of(new AtomicLong(Long.MAX_VALUE), Long.MAX_VALUE));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(42)), Arguments.of("not an atomic long"), Arguments.of(new Object()));
    }

    @Test
    void toAtomicLong_returnsCopyWithSameValue() {
        // given
        long originalValue = 42L;
        AtomicLong source = new AtomicLong(originalValue);
        // when
        AtomicLong result = AtomicLongConversions.toAtomicLong(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(originalValue, result.get(), "Result should contain the same long value");
        assertNotSame(source, result, "Result should be a different instance from the source");
    }

    @Test
    void toAtomicLong_invalidSource_throwsClassCastException() {
        // given
        Object notAnAtomicLong = "not a long";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicLongConversions.toAtomicLong(notAnAtomicLong, converter), "Casting a non‑AtomicLong should throw ClassCastException");
    }

    @Test
    void toAtomicLong_nullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicLongConversions.toAtomicLong(nullSource, converter), "Passing null should result in NullPointerException due to casting");
    }
}
