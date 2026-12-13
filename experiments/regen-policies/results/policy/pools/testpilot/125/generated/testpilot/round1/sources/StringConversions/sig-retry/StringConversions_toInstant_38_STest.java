package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toInstant_38_STest {

    @Test
    public void testToInstant() {
        // -----------------------------------------------------------------
        // Create a mock Converter that will be passed to every call.
        // The implementation of StringConversions.toInstant only needs
        // the converter's getOptions() method (which may be null) and,
        // for the custom‑object case, the convert(...) method.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // getOptions() is called unconditionally – return null to keep the
        // original behaviour of a “no‑options” converter.
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        // -----------------------------------------------------------------
        // 1. Null input should return null (converter is irrelevant)
        // -----------------------------------------------------------------
        assertNull(StringConversions.toInstant(null, mockConverter));

        // -----------------------------------------------------------------
        // 2. java.util.Date should be converted to the same epoch instant
        // -----------------------------------------------------------------
        Date epochDate = new Date(0L);
        Instant fromDate = StringConversions.toInstant(epochDate, mockConverter);
        assertEquals(Instant.EPOCH, fromDate);

        // -----------------------------------------------------------------
        // 3. ISO‑8601 string should be parsed to the correct instant
        // -----------------------------------------------------------------
        String iso = "2023-03-15T10:20:30Z";
        Instant fromString = StringConversions.toInstant(iso, mockConverter);
        assertEquals(Instant.parse(iso), fromString);

        // -----------------------------------------------------------------
        // 4. When a custom object is supplied, the provided Converter must be used
        // -----------------------------------------------------------------
        Instant expected = Instant.parse("2000-01-01T00:00:00Z");
        Object customSource = new Object();

        // configure mock: for the custom source, return the expected instant
        Mockito.when(mockConverter.convert(Mockito.eq(customSource), Mockito.eq(Instant.class)))
               .thenReturn(expected);

        Instant fromCustom = StringConversions.toInstant(customSource, mockConverter);
        assertEquals(expected, fromCustom);

        // verify that the converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(customSource, Instant.class);
    }
}
