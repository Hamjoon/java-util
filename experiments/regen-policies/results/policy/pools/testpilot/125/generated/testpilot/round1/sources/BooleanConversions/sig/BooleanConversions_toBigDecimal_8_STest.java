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
    public void testToBigDecimal() {
        // 1. Boolean true should become BigDecimal.ONE
        BigDecimal resultTrue = BooleanConversions.toBigDecimal(Boolean.TRUE, null);
        assertThat(resultTrue, is(BigDecimal.ONE));

        // 2. Boolean false should become BigDecimal.ZERO
        BigDecimal resultFalse = BooleanConversions.toBigDecimal(Boolean.FALSE, null);
        assertThat(resultFalse, is(BigDecimal.ZERO));

        // 3. Null input should return null (no conversion attempted)
        BigDecimal resultNull = BooleanConversions.toBigDecimal(null, null);
        assertThat(resultNull, is(nullValue()));

        // 4. Non‑boolean input should be delegated to the supplied Converter.
        //    We'll mock a Converter that expects a call with the original object
        //    and the target type BigDecimal.class, and returns a known value.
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
