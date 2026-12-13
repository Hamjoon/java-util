package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Tests for {@link BigDecimalConversions#toDate(Object, Converter)}.
 */
public class BigDecimalConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // 1. Direct conversion from a BigDecimal representing epoch seconds.
        //    The implementation treats the value as seconds and converts it to milliseconds.
        BigDecimal epochSeconds = new BigDecimal("1622548800000"); // 2021‑06‑01T12:00:00Z in seconds
        Date expectedDate = new Date(1622548800000L * 1000); // convert seconds to milliseconds
        Date actualDate = BigDecimalConversions.toDate(epochSeconds, null);
        assertEquals("BigDecimal should be converted to the correct Date (seconds → milliseconds)",
                     expectedDate, actualDate);

        // 2. Null source should result in null.
        assertNull("Null source should return null", BigDecimalConversions.toDate(null, null));

        // 3. Non‑BigDecimal source should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2021-06-01T00:00:00Z";
        Date expectedFromString = new Date(1622505600000L); // 2021‑06‑01T00:00:00Z
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date actualFromString = BigDecimalConversions.toDate(dateString, mockConverter);
        assertThat("Non‑BigDecimal source should be converted via the provided Converter",
                actualFromString, Matchers.sameInstance(expectedFromString));
    }
}
