package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toBigDecimal_Test {

    /**
     * Mocked Converter – the conversion logic does not depend on it.
     */
    @Mock
    private Converter mockConverter;

    @Test
    void toBigDecimal_whenAtomicBooleanTrue_returnsOne() {
        // GIVEN
        AtomicBoolean source = new AtomicBoolean(true);
        // WHEN
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(BigDecimal.ONE, result, "Expected ONE for true AtomicBoolean");
        // Verify that the converter was never touched.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigDecimal_whenAtomicBooleanFalse_returnsZero() {
        // GIVEN
        AtomicBoolean source = new AtomicBoolean(false);
        // WHEN
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, mockConverter);
        // THEN
        assertEquals(BigDecimal.ZERO, result, "Expected ZERO for false AtomicBoolean");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigDecimal_whenNullSource_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBigDecimal(source, mockConverter), "Null source should result in NPE");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toBigDecimal_whenAtomicBooleanTrue_andNullConverter_returnsOne() {
        // GIVEN
        AtomicBoolean source = new AtomicBoolean(true);
        Converter nullConverter = null;
        // WHEN
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, nullConverter);
        // THEN
        assertEquals(BigDecimal.ONE, result, "Converter is ignored – should still return ONE");
        // No interaction verification possible because the converter is null.
    }

    /* --------------------------------------------------------------
     *  Test group: toBigDecimal_invalidType
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_whenSourceIsNotAtomicBoolean_throwsClassCastException() {
        // GIVEN
        AtomicInteger wrongType = new AtomicInteger(5);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigDecimal(wrongType, nullConverter), "Providing a non‑AtomicBoolean should cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Test group: toBigDecimal_withConverter
     * -------------------------------------------------------------- */
    @Test
    void toBigDecimal_whenConverterProvided_isIgnored() {
        // GIVEN
        AtomicBoolean source = new AtomicBoolean(true);
        // Using a mock here mimics a “real” Converter instance without needing a concrete class.
        // already injected by Mockito
        Converter dummyConverter = mockConverter;
        // WHEN
        BigDecimal result = AtomicBooleanConversions.toBigDecimal(source, dummyConverter);
        // THEN
        assertEquals(BigDecimal.ONE, result, "Converter argument is ignored – should still return ONE");
        verifyNoInteractions(dummyConverter);
    }
}
