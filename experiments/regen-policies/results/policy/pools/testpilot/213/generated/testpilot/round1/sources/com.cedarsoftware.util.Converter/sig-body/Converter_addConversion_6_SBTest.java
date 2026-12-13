package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converter#addConversion(Class, Class, Convert)}.
 */
public class Converter_addConversion_6_SBTest {

    /** Simple source type used only for this test. */
    public static class SourceX {
        // no fields needed
    }

    /** Simple target type used only for this test. */
    public static class TargetX {
        private final String value;

        public TargetX(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddConversion() {
        // Arrange – create a mock Convert that knows how to turn SourceX into TargetX
        @SuppressWarnings("unchecked")
        Convert<SourceX, TargetX> mockConvert = (Convert<SourceX, TargetX>) Mockito.mock(Convert.class);

        SourceX source = new SourceX();
        TargetX expected = new TargetX("converted");

        // Define mock behaviour
        Mockito.when(mockConvert.convert(source, TargetX.class)).thenReturn(expected);

        // Act – register the conversion
        Convert<?, ?> returned = Converter.addConversion(SourceX.class, TargetX.class, mockConvert);

        // Assert – the returned Convert is the same instance we supplied
        assertSame("addConversion should return the supplied Convert instance", mockConvert, returned);

        // Act – use the Converter to perform the conversion
        Object actual = Converter.convert(source, TargetX.class);

        // Assert – the conversion result is exactly what the mock supplied
        assertSame("Converter should delegate to the registered Convert implementation", expected, actual);

        // Verify – the mock Convert was invoked exactly once with the expected arguments
        Mockito.verify(mockConvert, Mockito.times(1)).convert(source, TargetX.class);
    }
}
