package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toTimestamp(Object, Converter)}.
 */
public class LocalDateConversions_toTimestamp_8_STest {

    @Test
    public void testToTimestamp() {
        // -----------------------------------------------------------------
        // 1. Verify conversion of a java.time.LocalDate to java.sql.Timestamp.
        // -----------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2023, 1, 15);
        Converter mockConverter = Mockito.mock(Converter.class);

        Timestamp resultFromLocalDate = LocalDateConversions.toTimestamp(localDate, mockConverter);
        Timestamp expectedFromLocalDate = Timestamp.valueOf(localDate.atStartOfDay());

        assertEquals("LocalDate should be converted to Timestamp at start of day",
                expectedFromLocalDate, resultFromLocalDate);

        // The mock converter must not be invoked for a supported type.
        Mockito.verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2. Verify that for an unsupported type the supplied Converter is used.
        // -----------------------------------------------------------------
        String unsupportedInput = "unsupported";
        Timestamp fallbackTimestamp = new Timestamp(123456789L);
        Mockito.when(mockConverter.convert(unsupportedInput, Timestamp.class))
               .thenReturn(fallbackTimestamp);

        Timestamp resultFromUnsupported = LocalDateConversions.toTimestamp(unsupportedInput, mockConverter);

        assertSame("When the input type is unsupported, the Converter's result should be returned",
                fallbackTimestamp, resultFromUnsupported);

        // Ensure the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter).convert(unsupportedInput, Timestamp.class);
    }
}
