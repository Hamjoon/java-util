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
public class LocalDateConversions_toString_14_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a known LocalDate and a mock Converter (which should not be used)
        LocalDate date = LocalDate.of(2023, 5, 17);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = LocalDateConversions.toString(date, mockConverter);

        // Assert: the result matches the ISO‑8601 representation and the converter is untouched
        assertEquals("2023-05-17", result);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
