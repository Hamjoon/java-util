package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;

public class LocalDateConversions_toString_14_SBTest {

    @Test
    public void testToString() {
        // Arrange
        LocalDate date = LocalDate.of(2021, 12, 31);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String formatted = LocalDateConversions.toString(date, mockConverter);

        // Assert – correct ISO‑8601 formatting
        assertEquals("2021-12-31", formatted);

        // Act & Assert – passing a non‑LocalDate should result in ClassCastException
        try {
            LocalDateConversions.toString("not a date", mockConverter);
            fail("Expected ClassCastException when converting a non‑LocalDate object");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}
