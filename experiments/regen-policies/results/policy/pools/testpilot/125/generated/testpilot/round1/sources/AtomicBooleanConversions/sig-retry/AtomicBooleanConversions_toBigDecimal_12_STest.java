package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link AtomicBooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimalWithAtomicBooleans() {
        // Arrange
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        BigDecimal resultTrue = AtomicBooleanConversions.toBigDecimal(trueAtomic, mockConverter);
        BigDecimal resultFalse = AtomicBooleanConversions.toBigDecimal(falseAtomic, mockConverter);

        // Assert
        assertThat("AtomicBoolean true should convert to BigDecimal.ONE", resultTrue, is(BigDecimal.ONE));
        assertThat("AtomicBoolean false should convert to BigDecimal.ZERO", resultFalse, is(BigDecimal.ZERO));

        // Verify that the converter is never used for AtomicBoolean conversion
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalWithNullThrowsNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – this should throw NullPointerException according to the current implementation
        AtomicBooleanConversions.toBigDecimal(null, mockConverter);
    }
}
