package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class NumberConversions_integerTypeToBigDecimal_15_SBTest {

    @Test
    public void testIntegerTypeToBigDecimal() {
        // Arrange – a mock Converter that pretends to convert any input to a specific long value
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Long.class))).thenReturn(123L);

        // Act – call the method under test with a non‑numeric object (so the converter is used)
        BigDecimal resultFromObject = NumberConversions.integerTypeToBigDecimal(new Object(), mockConverter);

        // Assert – the result must be a BigDecimal representing the long supplied by the mock
        assertThat(resultFromObject, is(BigDecimal.valueOf(123L)));
        // Verify that the converter was indeed invoked once
        Mockito.verify(mockConverter, Mockito.times(1)).convert(any(), eq(Long.class));

        // Act – call the method with a genuine numeric type (Long) – the converter should not be used
        Mockito.reset(mockConverter); // clear previous interactions
        BigDecimal resultFromLong = NumberConversions.integerTypeToBigDecimal(Long.valueOf(456L), mockConverter);

        // Assert – the result must reflect the Long value directly
        assertThat(resultFromLong, is(BigDecimal.valueOf(456L)));
        // Verify that the converter was not called for a native integer type
        Mockito.verifyNoInteractions(mockConverter);
    }
}
