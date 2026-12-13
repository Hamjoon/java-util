package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import org.mockito.Mockito;

/**
 * Tests for {@link SealableList#equals(Object)}.
 */
public class SealableList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // 1. Equality with a plain List that has the same elements
        SealableList<String> sealable = new SealableList<String>();
        sealable.add("alpha");
        sealable.add("beta");

        List<String> plainList = new ArrayList<>(Arrays.asList("alpha", "beta"));
        assertTrue("SealableList should be equal to a plain List with the same elements",
                sealable.equals(plainList));

        // 2. Inequality with a different List
        List<String> differentList = new ArrayList<>(Arrays.asList("alpha"));
        assertFalse("SealableList should not be equal to a List with different contents",
                sealable.equals(differentList));

        // 3. Inequality with null
        assertFalse("SealableList should not be equal to null", sealable.equals(null));

        // 4. Inequality with another SealableList (delegates to List.equals, which expects a List)
        SealableList<String> anotherSealable = new SealableList<String>();
        anotherSealable.add("alpha");
        anotherSealable.add("beta");
        assertFalse("SealableList should not be equal to another SealableList (different type)",
                sealable.equals(anotherSealable));

        // 5. Delegation test using a Mockito mock List that forces equals to return true
        @SuppressWarnings("unchecked")
        List<String> mockList = (List<String>) Mockito.mock(List.class);
        Mockito.when(mockList.equals(Mockito.any())).thenReturn(true);

        SealableList<String> emptySealable = new SealableList<String>();
        // The underlying list inside emptySealable is empty; its equals will be delegated to mockList.equals(...)
        assertTrue("SealableList should return the result of the underlying list's equals method",
                emptySealable.equals(mockList));

        // Verify that the mock's equals method was indeed called
        Mockito.verify(mockList).equals(emptySealable);
    }
}
