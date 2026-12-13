package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class BooleanConversions_toBigDecimal_8_STest {

    @Test
    public void testTrueBecomesOne() {
        // Boolean true should become BigDecimal.ONE
        BigDecimal resultTrue = BooleanConversions.toBigDecimal(Boolean.TRUE, null);
        assertThat(resultTrue, is(BigDecimal.ONE));
    }

    @Test
    public void testFalseBecomesZero() {
        // Boolean false should become BigDecimal.ZERO
        BigDecimal resultFalse = BooleanConversions.toBigDecimal(Boolean.FALSE, null);
        assertThat(resultFalse, is(BigDecimal.ZERO));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        // The current implementation does not guard against null, so a NPE is expected.
        BooleanConversions.toBigDecimal(null, null);
    }

    @Test
    public void testNonBooleanDelegatedToConverter() {
        // Non‑boolean input should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer source = 42;
        BigDecimal expected = new BigDecimal("42.00");
        Mockito.when(mockConverter.convert(source, BigDecimal.class)).thenReturn(expected);

        BigDecimal resultFromConverter = BooleanConversions.toBigDecimal(source, mockConverter);
        assertThat(resultFromConverter, is(expected));

        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, BigDecimal.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
