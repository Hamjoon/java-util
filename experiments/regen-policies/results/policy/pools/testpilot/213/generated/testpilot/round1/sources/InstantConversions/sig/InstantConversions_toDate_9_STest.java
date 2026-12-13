package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // Arrange – a mock Converter that will be used only for non‑Instant inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣  Instant → Date conversion (should be handled directly, no delegation to the Converter)
        Instant nowInstant = Instant.now();
        Date expectedFromInstant = Date.from(nowInstant);
        Date actualFromInstant = InstantConversions.toDate(nowInstant, mockConverter);
        assertEquals("Instant should be converted to Date with the same epoch millis", expectedFromInstant, actualFromInstant);
        // Verify that the mock Converter was never invoked for the Instant case
        Mockito.verifyZeroInteractions(mockConverter);

        // 2️⃣  String → Date conversion (should delegate to the provided Converter)
        String isoString = "2023-01-01T12:34:56Z";
        Date expectedFromString = Date.from(Instant.parse(isoString));
        // Configure the mock to return the expected Date when asked to convert the String to Date
        Mockito.when(mockConverter.convert(isoString, Date.class)).thenReturn(expectedFromString);

        Date actualFromString = InstantConversions.toDate(isoString, mockConverter);
        assertEquals("String should be converted to Date via the supplied Converter", expectedFromString, actualFromString);
        // Verify that the mock Converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, Date.class);
    }
}
