package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;
// added static import
import static org.mockito.Mockito.verifyNoInteractions;

class AtomicBooleanConversions_toBigInteger_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real {@link Converter} instance used by most tests.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter can be created with a default ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps GC in larger test suites.
        realConverter = null;
    }

    @Test
    void toBigInteger_trueAtomicBoolean_returnsOne() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, realConverter);
        // then
        assertEquals(BigInteger.ONE, result, "AtomicBoolean true should convert to BigInteger.ONE");
    }

    @Test
    void toBigInteger_falseAtomicBoolean_returnsZero() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, realConverter);
        // then
        assertEquals(BigInteger.ZERO, result, "AtomicBoolean false should convert to BigInteger.ZERO");
    }

    @Test
    void toBigInteger_nonAtomicBoolean_throwsClassCastException() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toBigInteger(notAtomic, realConverter), "Passing a non‑AtomicBoolean should result in ClassCastException");
    }

    @Test
    void toBigInteger_nullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toBigInteger(nullSource, realConverter), "Passing null should result in NullPointerException due to cast");
    }

    @Test
    void toBigInteger_trueAtomicBooleanWithMockConverter_returnsOne_andIgnoresConverter() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        Converter mockConverter = Mockito.mock(Converter.class);
        // when
        BigInteger result = AtomicBooleanConversions.toBigInteger(source, mockConverter);
        // then
        assertEquals(BigInteger.ONE, result, "AtomicBoolean true should convert to BigInteger.ONE even when a mock Converter is supplied");
        // The method should not interact with the Converter at all.
        verifyNoInteractions(mockConverter);
    }
}