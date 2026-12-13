package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toString(Object, Converter)}.
 */
public class LocalDateConversions_toString_14_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the implementation does not use it for LocalDate)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal LocalDate conversion
        LocalDate date = LocalDate.of(2021, 12, 31);
        String result = LocalDateConversions.toString(date, mockConverter);
        assertEquals("2021-12-31", result);
    }

    @Test
    public void testToStringWithNull() {
        // Arrange – a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // The method is expected to throw NullPointerException when given a null LocalDate
        assertThrows(NullPointerException.class,
                () -> LocalDateConversions.toString(null, mockConverter));
    }
}
