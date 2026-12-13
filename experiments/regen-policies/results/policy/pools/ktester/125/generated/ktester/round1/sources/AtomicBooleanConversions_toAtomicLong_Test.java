package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toAtomicLong_Test {

    @Mock
    Converter // Converter is not used by the method, but required for the signature
    mockConverter;

    @Test
    void toAtomicLong_whenAtomicBooleanTrue_returnsAtomicLongWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(1L, result.get(), "AtomicLong should contain 1 when source is true");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanFalse_returnsAtomicLongWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(0L, result.get(), "AtomicLong should contain 0 when source is false");
    }

    @Test
    void toAtomicLong_whenSourceIsNotAtomicBoolean_throwsClassCastException() {
        // given
        Object notAnAtomicBoolean = "some string";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicLong(notAnAtomicBoolean, mockConverter), "A non‑AtomicBoolean source should cause a ClassCastException");
    }

    @Test
    void toAtomicLong_whenSourceIsNull_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toAtomicLong(nullSource, mockConverter), "A null source should cause a NullPointerException when the method attempts to call get()");
    }

    @Test
    void toAtomicLong_whenSourceIsAtomicInteger_throwsClassCastException() {
        // given
        AtomicInteger source = new AtomicInteger(5);
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toAtomicLong(source, mockConverter), "Passing an AtomicInteger should trigger a ClassCastException");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanTrue_andNullConverter_returnsAtomicLongWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter nullConverter = null;
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, nullConverter);
        // then
        assertNotNull(result);
        assertEquals(1L, result.get(), "Converter is ignored – true should map to 1");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanFalse_andNullConverter_returnsAtomicLongWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        Converter nullConverter = null;
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, nullConverter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get(), "Converter is ignored – false should map to 0");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanTrue_andThrowingConverter_returnsAtomicLongWithOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(1L, result.get(), "Even a throwing converter must be ignored");
    }

    @Test
    void toAtomicLong_whenAtomicBooleanFalse_andThrowingConverter_returnsAtomicLongWithZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get(), "Even a throwing converter must be ignored");
    }

    @Test
    void toAtomicLong_returnsNewAtomicLong_notAffectedByLaterChangesToSource_true() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // mutate the original after conversion
        source.set(false);
        // then
        assertEquals(1L, result.get(), "Returned AtomicLong must retain the original value (1) even after source is mutated");
    }

    @Test
    void toAtomicLong_returnsNewAtomicLong_notAffectedByLaterChangesToSource_false() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        AtomicLong result = AtomicBooleanConversions.toAtomicLong(source, mockConverter);
        // mutate the original after conversion
        source.set(true);
        // then
        assertEquals(0L, result.get(), "Returned AtomicLong must retain the original value (0) even after source is mutated");
    }
}
