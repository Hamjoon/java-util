package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange
        Year year = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String resultFromYear = YearConversions.toString(year, mockConverter);
        String resultFromNull = YearConversions.toString(null, mockConverter);

        // Assert
        assertEquals("2023", resultFromYear);
        assertNull(resultFromNull);

        // The converter should not be invoked for a Year instance or a null value.
        // Using verifyNoMoreInteractions which is available across Mockito versions.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
