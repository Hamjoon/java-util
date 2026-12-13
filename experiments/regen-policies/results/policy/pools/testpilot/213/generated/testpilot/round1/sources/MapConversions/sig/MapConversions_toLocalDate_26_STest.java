package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toLocalDate(Object, Converter)}.
 */
public class MapConversions_toLocalDate_26_STest {

    @Test
    public void testToLocalDate() {
        // Arrange
        LocalDate expected = LocalDate.of(2022, 5, 20);
        String source = "2022-05-20";

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(LocalDate.class)))
               .thenReturn(expected);

        // Act
        LocalDate actual = MapConversions.toLocalDate(source, mockConverter);

        // Assert
        assertEquals("The converted LocalDate should match the expected value", expected, actual);
        Mockito.verify(mockConverter).convert(Mockito.eq(source), Mockito.eq(LocalDate.class));
    }
}
