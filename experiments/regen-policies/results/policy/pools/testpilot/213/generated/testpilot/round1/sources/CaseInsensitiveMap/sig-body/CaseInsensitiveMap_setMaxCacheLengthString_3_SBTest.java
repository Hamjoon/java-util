package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBTest {

    @Test
    public void testSetMaxCacheLengthString() {
        // Preserve original value to avoid side‑effects for other tests
        int original = CaseInsensitiveString.maxCacheLengthString;
        try {
            // ---- Valid length (>= 10) ----
            CaseInsensitiveMap.setMaxCacheLengthString(20);
            assertEquals("The max cache length should be updated to the valid value.", 20,
                    CaseInsensitiveString.maxCacheLengthString);

            // ---- Invalid length (< 10) ----
            try {
                CaseInsensitiveMap.setMaxCacheLengthString(5);
                fail("Expected IllegalArgumentException```java
package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_setMaxCacheLengthString_3_SBTest {

    @Test
    public void testSetMaxCacheLengthString() {
        // Preserve original value to avoid side‑effects for other tests
        int original = CaseInsensitiveString.maxCacheLengthString;
        try {
            // ---- Valid length (>= 10) ----
            CaseInsensitiveMap.setMaxCacheLengthString(20);
            assertEquals("The max cache length should be updated to the valid value.", 20,
                    CaseInsensitiveString.maxCacheLengthString);

            // ---- Invalid length (< 10) ----
            try {
                CaseInsensitiveMap.setMaxCacheLengthString(5);
                fail("Expected IllegalArgumentException for length < 10");
            } catch (IllegalArgumentException e) {
                assertEquals("Max cache String length must be at least 10.", e.getMessage());
            }
        } finally {
            // Restore original value so other tests are not affected
            CaseInsensitiveString.maxCacheLengthString = original;
        }
    }
}
