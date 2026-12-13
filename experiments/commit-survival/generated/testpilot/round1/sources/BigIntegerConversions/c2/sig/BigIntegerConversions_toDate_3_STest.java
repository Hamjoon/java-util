package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.Date;

/**
 * Tests for {@link BigIntegerConversions#toDate(Object, Converter)}.
 */
public class BigIntegerConversions_toDate_3_STest {

    @Test
    public void testToDate() {
        // Arrange
        BigInteger epochMillis = new BigInteger("1622548800000"); // 2021-06-01T12:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal conversion
        Date date = BigIntegerConversions.toDate(epochMillis, mockConverter);

        // Assert – the date should represent the same instant as the BigInteger value
        assertNotNull("Resulting Date should not be null for non‑null input", date);
        assertThat("Date time should equal the BigInteger epoch milliseconds",
                date.getTime(), Matchers.is(epochMillis.longValue()));

        // Act – null input handling
        Date nullDate = BigIntegerConversions.toDate(null, mockConverter);

        // Assert – null input should yield null output
        assertNull("Resulting Date should be null when input is null", nullDate);
    }
}
