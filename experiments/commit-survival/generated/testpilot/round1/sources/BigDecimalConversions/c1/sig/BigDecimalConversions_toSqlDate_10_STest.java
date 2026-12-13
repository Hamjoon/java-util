package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Date;

import static org.junit.Assert.assertEquals;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_10_STest {

    @Test
    public void testToSqlDate() {
        // Arrange – a BigDecimal that represents a known epoch‑millisecond value.
        long epochMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        BigDecimal from = new BigDecimal(epochMillis);

        // A mock Converter is supplied even though the implementation does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the conversion.
        Date sqlDate = BigDecimalConversions.toSqlDate(from, mockConverter);

        // Assert – the resulting java.sql.Date must contain the same millisecond value.
        assertEquals(new Date(epochMillis), sqlDate);
        assertThat(sqlDate.getTime(), is(epochMillis));

        // Also verify that the mock Converter was never interacted with,
        // confirming that the conversion does not delegate to it.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
