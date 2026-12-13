package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;

import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Tests for {@link YearConversions#toBigDecimal(Object, Converter)}.
 */
public class YearConversions_toBigDecimal_10_SBTest {

    @Test
    public void testToBigDecimal() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that simply returns the integer value 2022
        // for any conversion request.  This mimics the behaviour of the real
        // Converter when it can successfully turn the supplied object into an
        // int (the value that YearConversions#toInt ultimately uses).
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), any())).thenReturn(2022);

        // --------------------------------------------------------------------
        // Act – invoke the method under test with a variety of input types.
        // The method should delegate to YearConversions#toInt which, in turn,
        // uses the supplied Converter.  The returned BigDecimal must therefore
        // represent the integer 2022.
        // --------------------------------------------------------------------
        BigDecimal fromInteger   = YearConversions.toBigDecimal(Integer.valueOf(2022), mockConverter);
        BigDecimal fromString    = YearConversions.toBigDecimal("2022", mockConverter);
        BigDecimal fromLong      = YearConversions.toBigDecimal(Long.valueOf(2022L), mockConverter);
        BigDecimal fromNull      = YearConversions.toBigDecimal(null, mockConverter); // null is treated as 0 by toInt

        // --------------------------------------------------------------------
        // Assert – verify that the results are exactly what we expect.
        // --------------------------------------------------------------------
        assertThat(fromInteger, is(BigDecimal.valueOf(2022)));
        assertThat(fromString,  is(BigDecimal.valueOf(2022)));
        assertThat(fromLong,    is(BigDecimal.valueOf(2022)));
        // When the source object is null, YearConversions#toInt returns 0,
        // therefore the BigDecimal result should be 0.
        assertThat(fromNull,    is(BigDecimal.ZERO));

        // --------------------------------------------------------------------
        // Verify – ensure the mock Converter was actually called for the
        // non‑null inputs.  The null case should not trigger a conversion.
        // --------------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(3)).convert(any(), any());
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
