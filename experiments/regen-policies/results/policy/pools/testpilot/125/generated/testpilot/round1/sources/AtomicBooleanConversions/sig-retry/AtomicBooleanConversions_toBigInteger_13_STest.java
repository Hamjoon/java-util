package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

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

        // Assert
        assertThat("AtomicBoolean true should convert to BigInteger.ONE", resultTrue, is(BigInteger.ONE));
        assertThat("AtomicBoolean false should convert to BigInteger.ZERO", resultFalse, is(BigInteger.ZERO));

        // Verify that the supplied Converter is never invoked for AtomicBoolean inputs
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToBigInteger_NullInput_ThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> AtomicBooleanConversions.toBigInteger(null, mockConverter));

        // Verify that the supplied Converter is never invoked for null input
        Mockito.verifyNoInteractions(mockConverter);
    }
}
