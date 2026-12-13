package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion when the source object is already an Instant.
        //    The Converter should not be consulted.
        // -----------------------------------------------------------------
        Converter noOpConverter = Mockito.mock(Converter.class);
        Instant instantFromNumber = Instant.ofEpochMilli(1_234_567L);
        Date resultFromInstant = InstantConversions.toDate(instantFromNumber, noOpConverter);
        assertEquals(new Date(1_234_567L), resultFromInstant);
        // No interaction with the mock because the value is already an Instant.
        Mockito.verifyNoInteractions(noOpConverter);

        // -----------------------------------------------------------------
        // 2. Indirect conversion when the source object needs the Converter.
        //    Here we pass a String that the mock Converter will turn into an
        //    Instant. The resulting Date must reflect the instant returned by
        //    the mock.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the behaviour of the mock: converting the String "987654321"
        // to an Instant representing that epoch‑millisecond value.
        Instant expectedInstant = Instant.ofEpochMilli(987_654_321L);
        Mockito.when(mockConverter.convert("987654321", Instant.class))
               .thenReturn(expectedInstant);

        Date resultFromString = InstantConversions.toDate("987654321", mockConverter);
        assertEquals(new Date(987_654_321L), resultFromString);

        // Verify that the mock was called exactly once with the expected args.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("987654321", Instant.class);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
