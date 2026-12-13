package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class CompactSet_isCaseInsensitive_20_STest {

    @Test
    public void testIsCaseInsensitive() throws Exception {
        // Create a default CompactSet instance
        CompactSet<String> set = new CompactSet<>();

        // Access the protected isCaseInsensitive() method via reflection
        Method isCaseInsensitiveMethod = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        isCaseInsensitiveMethod.setAccessible(true);

        // Invoke the method and capture the result
        boolean caseInsensitive = (Boolean) isCaseInsensitiveMethod.invoke(set);

        // By default a newly created CompactSet should be case‑sensitive, i.e., false
        assertFalse("CompactSet should be case‑sensitive by default", caseInsensitive);
    }
}
