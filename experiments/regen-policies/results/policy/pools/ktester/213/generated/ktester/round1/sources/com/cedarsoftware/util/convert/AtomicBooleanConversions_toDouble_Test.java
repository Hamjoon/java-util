package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toDouble_Test {

    /**
     * The Converter is not used by {@code AtomicBooleanConversions.toDouble} but the
     *  method signature requires it, so we provide a mock to satisfy the contract.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Minimal stub implementation of {@link Converter}. The conversion methods
     * are irrelevant for the {@code toDouble} tests because the method never
     * invokes the converter.
     */
//     private static class MockConverter implements Converter {
        // No methods to implement for the purpose of these tests.
    }

    private static Stream<Arguments> provideTrueAtomicBooleanAndConverters() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), null));
    }

    private static Stream<Arguments> provideFalseAtomicBooleanAndConverters() {
        return Stream.of(Arguments.of(new AtomicBoolean(false), null));
    }

    @Test
    void toDouble_returnsOneWhenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Double result = AtomicBooleanConversions.toDouble(source, mockConverter);
        // then
        assertEquals(Double.valueOf(1.0), result, "AtomicBoolean true should be converted to Double 1.0");
    }

    @Test
    void toDouble_returnsZeroWhenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Double result = AtomicBooleanConversions.toDouble(source, mockConverter);
        // then
        assertEquals(Double.valueOf(0.0), result, "AtomicBoolean false should be converted to Double 0.0");
    }

    @Test
    void toDouble_throwsClassCastExceptionWhenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toDouble(notAtomic, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @Test
    void toDouble_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toDouble(nullSource, mockConverter), "Passing null as the source should result in NullPointerException");
    }

    @Test
    void toDouble_throwsClassCastExceptionWhenSourceIsIncompatible() {
        // given
        Object notAtomic = "some string";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toDouble(notAtomic, mockConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }
}