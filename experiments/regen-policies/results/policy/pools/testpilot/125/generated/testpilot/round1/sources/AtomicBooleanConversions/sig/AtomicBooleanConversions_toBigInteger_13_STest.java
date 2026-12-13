package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.InOrder;

/**
 * Tests for {@link AtomicBooleanConversions#toBigInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange
        AtomicBoolean trueFlag = new AtomicBoolean(true);
        AtomicBoolean falseFlag = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueFlag, mockConverter);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseFlag, mockConverter);
        BigInteger resultNull = AtomicBooleanConversions.toBigInteger(null, mockConverter);

        // Assert
        assertThat("AtomicBoolean true should convert to BigInteger.ONE", resultTrue, is(BigInteger.ONE));
        assertThat("AtomicBoolean false should convert to BigInteger.ZERO", resultFalse, is(BigInteger.ZERO));
        assertNull("Null input should return null", resultNull);

        // Verify that the supplied Converter is never invoked for AtomicBoolean inputs
        Mockito.verifyNoInteractions(mockConverter);
    }
}
