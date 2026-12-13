package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;

/**
 * Tests for {@link LocalDateConversions#toString(Object, Converter)}.
 */
public class LocalDateConversions_toString_14_SBTest {

    @Test
    public void testToString() {
        // Normal conversion – a valid LocalDate should be formatted as ISO_LOCAL_DATE.
        LocalDate date = LocalDate.of(2023, 5, 17);
        String formatted = LocalDateConversions.toString(date, null);
        assertEquals("2023-05-17", formatted);

        // The method should ignore the Converter argument; verify with a mock.
        Converter mockConverter = Mockito.mock(Converter.class);
        String formattedWithMock = LocalDateConversions.toString(date, mockConverter);
        assertEquals("2023-05-17", formattedWithMock);
        Mockito.verifyNoInteractions(mockConverter);

        // Passing a null source should result in a NullPointerException
        try {
            LocalDateConversions.toString(null, null);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Passing an object of the wrong type should result in a ClassCastException
        try {
            LocalDateConversions.toString("2023-05-17", null);
            fail("Expected ClassCastException when source is not a LocalDate");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
