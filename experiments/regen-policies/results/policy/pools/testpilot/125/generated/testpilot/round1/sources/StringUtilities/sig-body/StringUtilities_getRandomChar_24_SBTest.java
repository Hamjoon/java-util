package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;
import org.mockito.Mockito;

public class StringUtilities_getRandomChar_24_SBTest {

    @Test
    public void testGetRandomChar() {
        // Create a mock Random that we can control
        Random mockRandom = Mockito.mock(Random.class);

        // ---- lower‑case, first letter (index 0) -> 'a' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0);
        String lowerA = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("a", lowerA);

        // ---- upper‑case, first letter (index 0) -> 'A' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(0);
        String upperA = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("A", upperA);

        // ---- lower‑case, middle letter (index 13) -> 'n' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(13);
        String lowerN = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("n", lowerN);

        // ---- upper‑case, middle letter (index 13) -> 'N' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(13);
        String upperN = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("N", upperN);

        // ---- lower‑case, last letter (index 25) -> 'z' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(25);
        String lowerZ = StringUtilities.getRandomChar(mockRandom, false);
        assertEquals("z", lowerZ);

        // ---- upper‑case, last letter (index 25) -> 'Z' ----
        Mockito.when(mockRandom.nextInt(26)).thenReturn(25);
        String upperZ = StringUtilities.getRandomChar(mockRandom, true);
        assertEquals("Z", upperZ);
    }
}
