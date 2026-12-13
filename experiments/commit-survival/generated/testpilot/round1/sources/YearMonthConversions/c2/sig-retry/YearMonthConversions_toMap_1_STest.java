package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.YearMonthConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.YearMonth;
import java.util.Map;

import static org.junit.Assert.*;

public class YearMonthConversions_toMap_1_STest {

    @Test
    public void testToMap_ValidInput() {
        // Arrange
        YearMonth ym = YearMonth.of(2023, 5);
        Converter mockConverter = Mockito.mock(Converter.class);
        // The converter is not used by the current implementation, but we provide a mock to satisfy the signature.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Map result = YearMonthConversions.toMap(ym, mockConverter);

        // Assert – normal conversion
        assertNotNull("Resulting map should not be null for a valid YearMonth", result);
        assertTrue("Result should be an instance of CompactLinkedMap", result instanceof CompactLinkedMap);
        assertEquals("Year value should be 2023", 2023, result.get("year"));
        assertEquals("Month value should be 5", 5, result.get("month"));
    }

    @Test
    public void testToMap_NullInput_ShouldThrowNPE() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act & Assert
        try {
            YearMonthConversions.toMap(null, mockConverter);
            fail("Expected NullPointerException when source YearMonth is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
