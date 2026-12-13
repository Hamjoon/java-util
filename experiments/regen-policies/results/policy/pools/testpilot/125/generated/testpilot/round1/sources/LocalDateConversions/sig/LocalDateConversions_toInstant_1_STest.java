package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toInstant(Object, Converter)}.
 */
public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (not used for the types we test)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Pass an Instant – the method should return the same instance.
        Instant now = Instant.now();
        Instant resultFromInstant = LocalDateConversions.toInstant(now, mockConverter);
        assertSame("When the source object is already an Instant it should be returned unchanged",
                now, resultFromInstant);

        // 2) Pass a java.util.Date – it should be converted to the equivalent Instant.
        Date date = new Date(123_456_789L); // a deterministic epoch‑millis value
        Instant expectedFromDate = date.toInstant();
        Instant resultFromDate = LocalDateConversions.toInstant(date, mockConverter);
        assertEquals("Date should be converted to the same Instant value",
                expectedFromDate, resultFromDate);
    }
}
