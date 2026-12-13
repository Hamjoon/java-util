package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toString_17_SUTest {

    @Test
    public void testToString() {
        // Arrange – a known instant (the epoch) and a fresh Converter instance.
        Date epoch = new Date(0L);                         // 1970‑01‑01T00:00:00.000Z
        Converter converter = new Converter(new ConverterOptions()); // default conversion engine

        // Act – ask DateConversions to turn the Date into a String.
        String isoString = DateConversions.toString(epoch, converter);

        // Assert – the result must be the ISO‑8601 UTC representation used by json‑io.
        assertEquals("1970-01-01T00:00:00.000Z", isoString);

        // Additional sanity checks (still within the same test method as required).
        // Null input should yield null.
        assertNull(DateConversions.toString(null, converter));

        // Non‑date objects are delegated to their own toString implementation.
        assertEquals("12345", DateConversions.toString(12345, converter));
    }
}
