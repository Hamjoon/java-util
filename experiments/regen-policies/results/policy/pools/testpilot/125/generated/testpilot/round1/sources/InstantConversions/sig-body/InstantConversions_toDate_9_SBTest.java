package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion when the source object is already a Number.
        //    The Converter should not be consulted.
        // -----------------------------------------------------------------
        Converter noOpConverter = Mockito.mock(Converter.class);
        Date resultFromNumber = InstantConversions.toDate(1_234_567L, noOpConverter);
        assertEquals(new Date(1_234_567L), resultFromNumber);
        // No interaction with the mock because the value is already a Number.
        Mockito.verifyNoInteractions(noOpConverter);

        // -----------------------------------------------------------------
        // 2. Indirect conversion when the source object needs the Converter.
        //    Here we pass a String that the mock Converter will turn into a
        //    Long. The resulting Date must reflect the long value returned by
        //    the mock.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the behaviour of the mock: converting the String "987654321"
        // to a Long value 987_654_321L.
        Mockito.when(mockConverter.convert("987654321", Long.class))
               .thenReturn(987_654_321L);

        Date resultFromString = InstantConversions.toDate("987654321", mockConverter);
        assertEquals(new Date(987_654_321L), resultFromString);

        // Verify that the mock was called exactly once with the expected args.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("987654321", Long.class);
        // No other interactions should have occurred.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
