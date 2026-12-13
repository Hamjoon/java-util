package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.Collections;

/**
 * Tests for {@link BigIntegerConversions#toLocalDate(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDate_9_STest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a BigInteger (epoch‑day) to LocalDate.
        // -----------------------------------------------------------------
        // 18517 days after 1970‑01‑01 is 2020‑09‑01.
        BigInteger epochDays = BigInteger.valueOf(18517L);
        LocalDate expectedDate = LocalDate.ofEpochDay(18517L);

        // Create a mock Converter that safely returns an empty options map.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        LocalDate actualDate = BigIntegerConversions.toLocalDate(epochDays, mockConverter);
        assertEquals("BigInteger epoch‑day should be converted to the correct LocalDate",
                     expectedDate, actualDate);

        // -----------------------------------------------------------------
        // 2) Conversion when the source object is not a BigInteger.
        //    The method should delegate to the supplied Converter.
        // -----------------------------------------------------------------
        String dateString = "2020-09-01";
        LocalDate delegatedDate = LocalDate.of(2020, 9, 1);

        // Configure the mock to return the expected LocalDate when asked.
        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(delegatedDate);

        LocalDate resultFromString = BigIntegerConversions.toLocalDate(dateString, mockConverter);
        assertEquals("When source is not a BigInteger, conversion should be delegated to the Converter",
                     delegatedDate, resultFromString);

        // Verify that the mock was indeed called once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, LocalDate.class);
    }
}
