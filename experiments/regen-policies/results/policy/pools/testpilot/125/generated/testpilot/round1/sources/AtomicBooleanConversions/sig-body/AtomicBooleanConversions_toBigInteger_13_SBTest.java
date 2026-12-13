package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act & Assert – true value
        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueAtomic, mockConverter);
        assertThat(resultTrue, Matchers.is(BigInteger.ONE));

        // Act & Assert – false value
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseAtomic, mockConverter);
        assertThat(resultFalse, Matchers.is(BigInteger.ZERO));

        // Act & Assert – null argument should throw NullPointerException
        try {
            AtomicBooleanConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Act & Assert – non‑AtomicBoolean argument should throw ClassCastException
        try {
            AtomicBooleanConversions.toBigInteger("not an atomic boolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
