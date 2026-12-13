package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toBigInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // ----- 1. Direct conversion of AtomicBoolean values -----
        AtomicBoolean atomicTrue = new AtomicBoolean(true);
        AtomicBoolean atomicFalse = new AtomicBoolean(false);

        // The converter argument is not used for AtomicBoolean, so we can pass a mock.
        Converter mockConverter = Mockito.mock(Converter.class);

        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(atomicTrue, mockConverter);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(atomicFalse, mockConverter);

        assertEquals("AtomicBoolean true should become BigInteger.ONE", BigInteger.ONE, resultTrue);
        assertEquals("AtomicBoolean false should become BigInteger.ZERO", BigInteger.ZERO, resultFalse);

        // ----- 2. Null handling -----
        // The implementation does not guard against a null source, so we expect a NPE.
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toBigInteger(null, mockConverter));

        // ----- 3. Delegation to the supplied Converter for non‑AtomicBoolean objects -----
        // Prepare a mock Converter that will be called when the source object is not an AtomicBoolean.
        Converter delegatingConverter = Mockito.mock(Converter.class);
        Boolean boolTrue = Boolean.TRUE;
        Boolean boolFalse = Boolean.FALSE;
        BigInteger expectedFromTrue = new BigInteger("42");
        BigInteger expectedFromFalse = new BigInteger("-7");

        // Stub the converter behaviour.
        Mockito.when(delegatingConverter.convert(boolTrue, BigInteger.class)).thenReturn(expectedFromTrue);
        Mockito.when(delegatingConverter.convert(boolFalse, BigInteger.class)).thenReturn(expectedFromFalse);

        // Invoke the method with a plain Boolean; it should delegate to the converter.
        BigInteger delegatedTrue = AtomicBooleanConversions.toBigInteger(boolTrue, delegatingConverter);
        BigInteger delegatedFalse = AtomicBooleanConversions.toBigInteger(boolFalse, delegatingConverter);

        assertThat("Converter should be used for Boolean true", delegatedTrue, Matchers.is(expectedFromTrue));
        assertThat("Converter should be used for Boolean false", delegatedFalse, Matchers.is(expectedFromFalse));

        // Verify that the converter was indeed called with the expected arguments.
        Mockito.verify(delegatingConverter).convert(boolTrue, BigInteger.class);
        Mockito.verify(delegatingConverter).convert(boolFalse, BigInteger.class);
    }
}
