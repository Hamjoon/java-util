package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // ----- happy path: convert a LocalDateTime to a double epoch value -----
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 12, 30, 45, 123_456_789);
        double expected = ldt.toEpochSecond(ZoneOffset.UTC) + ldt.getNano() / 1_000_000_000d;

        // Mock a Converter that returns a non‑null ConverterOptions with a valid ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        double actual = LocalDateTimeConversions.toDouble(ldt, mockConverter);
        assertEquals("The double representation of the LocalDateTime is incorrect",
                expected, actual, 1e-12);

        // ----- error path: passing an unsupported type should raise IllegalArgumentException -----
        try {
            LocalDateTimeConversions.toDouble("not a date", mockConverter);
            fail("Expected IllegalArgumentException when converting an unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
