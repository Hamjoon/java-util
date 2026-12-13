package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.Date;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_SBTest {

    @Test
    public void testToDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "anyStringWillDo";
        long expectedMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z

        // The NumberConversions.toDate method ultimately calls NumberConversions.toLong,
        // which in turn calls Converter.convert(..., Long.class).  Stub that call.
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedMillis);

        // Act
        Date actualDate = NumberConversions.toDate(source, mockConverter);

        // Assert
        assertEquals(new Date(expectedMillis), actualDate);
        // Verify that the converter was asked to convert the input to a Long exactly once.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
    }
}
