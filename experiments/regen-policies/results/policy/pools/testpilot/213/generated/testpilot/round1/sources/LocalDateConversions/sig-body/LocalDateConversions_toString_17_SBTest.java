package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.LocalDate;

public class LocalDateConversions_toString_17_SBTest {

    @Test
    public void testToString() {
        // Arrange
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – normal case
        String formatted = LocalDateConversions.toString(date, mockConverter);

        // Assert – correct ISO‑8601 formatting
        assertEquals("2023-05-17", formatted);

        // Act & Assert – passing a non‑LocalDate should throw ClassCastException
        try {
            LocalDateConversions.toString("2023-05-17", mockConverter);
            fail("Expected ClassCastException when passing a non‑LocalDate object");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Act & Assert – passing null should throw NullPointerException
        try {
            LocalDateConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
