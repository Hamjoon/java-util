package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Tests for {@code BigDecimalConversions#toTimestamp(Object, Converter)}.
 */
public class BigDecimalConversions_toTimestamp_11_STest {

    @Test
    public void testToTimestamp() {
        /* -------------------------------------------------
         *  1. Convert a BigDecimal (treated as milliseconds since epoch)
         * ------------------------------------------------- */
        Converter mockNumeric = Mockito.mock(Converter.class);
        BigDecimal bd = new BigDecimal("1622547800123"); // 2021‑06‑01 10:30:00.123 UTC
        Timestamp tsFromBigDecimal = BigDecimalConversions.toTimestamp(bd, mockNumeric);

        assertNotNull("Resulting Timestamp should not be null", tsFromBigDecimal);
        assertEquals("Timestamp should represent the same instant as the BigDecimal value",
                     bd.longValue(), tsFromBigDecimal.getTime());

        // The numeric conversion must not delegate to the Converter.
        Mockito.verifyNoInteractions(mockNumeric);

        /* -------------------------------------------------
         *  2. Convert a String – the implementation should delegate
         *     to the supplied Converter when it cannot handle the
         *     value directly.
         * ------------------------------------------------- */
        Converter mockString = Mockito.mock(Converter.class);
        String stringInput = "anyStringThatIsNotDirectlyParsable";
        Timestamp expectedTimestamp = new Timestamp(12345L);

        // Configure the mock to return the expected Timestamp.
        Mockito.when(mockString.convert(stringInput, Timestamp.class)).thenReturn(expectedTimestamp);

        Timestamp tsFromString = BigDecimalConversions.toTimestamp(stringInput, mockString);

        assertSame("The method should return the Timestamp supplied by the Converter",
                   expectedTimestamp, tsFromString);
        Mockito.verify(mockString).convert(stringInput, Timestamp.class);
        Mockito.verifyNoMoreInteractions(mockString);
    }
}
