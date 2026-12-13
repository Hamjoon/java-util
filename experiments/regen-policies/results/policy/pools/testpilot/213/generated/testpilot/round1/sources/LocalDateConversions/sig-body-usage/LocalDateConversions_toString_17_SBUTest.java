package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateConversions_toString_17_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a known LocalDate and a mock Converter (not used by the method)
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        String result = LocalDateConversions.toString(date, mockConverter);

        // Assert: the result matches ISO_LOCAL_DATE format
        assertEquals("2023-05-17", result);
        // Also verify using Hamcrest for demonstration
        assertThat(result, matchesPattern("\\d{4}-\\d{2}-\\d{2}"));
        assertThat(result, is("2023-05-17"));

        // Edge case: passing null should throw a NullPointerException
        try {
            LocalDateConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Edge case: passing an object of wrong type should throw a ClassCastException
        try {
            LocalDateConversions.toString("not a LocalDate", mockConverter);
            fail("Expected ClassCastException when 'from' is not a LocalDate");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}
