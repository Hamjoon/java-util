package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 */
public class MapConversions_toByte_2_SBTest {

    @Test
    public void testToByte() {
        // -----------------------------------------------------------------
        // Scenario 1: the source object is already a Byte – the converter
        // should not be invoked and the same Byte instance (or an equal one)
        // must be returned.
        // -----------------------------------------------------------------
        Converter mockConverter1 = Mockito.mock(Converter.class);
        Byte sourceByte = (byte) 42;
        Byte resultByte = MapConversions.toByte(sourceByte, mockConverter1);
        assertEquals("When the source is a Byte the same value must be returned", sourceByte, resultByte);
        // No interaction with the converter is expected.
        Mockito.verifyZeroInteractions(mockConverter1);

        // -----------------------------------------------------------------
        // Scenario 2: the source object is a String that represents a number.
        // The method should delegate to the provided Converter, asking it to
        // convert the String to a Byte.
        // -----------------------------------------------------------------
        Converter mockConverter2 = Mockito.mock(Converter.class);
        String sourceString = "127";
        Byte expectedByte = (byte) 127;
        // Configure the mock to return the expected Byte when asked.
        Mockito.when(mockConverter2.convert(sourceString, Byte.class)).thenReturn(expectedByte);

        Byte resultFromString = MapConversions.toByte(sourceString, mockConverter2);
        assertEquals("The converter should be used to turn a numeric String into a Byte",
                     expectedByte, resultFromString);
        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(mockConverter2).convert(sourceString, Byte.class);
    }
}
