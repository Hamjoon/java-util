package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReflectionUtils_getDeepDeclaredFieldMap_7_SBDTest {

    // Simple inheritance hierarchy to exercise duplicate field names and inherited fields
    static class Base {
        private int duplicate;          // same name as in Sub
        public String baseField;
    }

    static class Sub extends Base {
        private int duplicate;          // hides Base.duplicate
        protected double subField;
    }

    @Test
    public void testGetDeepDeclaredFieldMap() {
        // Act
        Map<String, Field> fieldMap = ReflectionUtils.getDeepDeclaredFieldMap(Sub.class);

        // Assert basic contract
        assertNotNull("Resulting map must not be null", fieldMap);
        // Expected fields:
        // 1. Sub.duplicate  -> simple name "duplicate"
        // 2. Base.duplicate  -> qualified name "BaseClassName.duplicate"
        // 3. baseField       -> simple name
        // 4. subField        -> simple name
        assertEquals("Map should contain exactly four entries", 4, fieldMap.size());

        // 1. Verify the simple‑named duplicate comes from Sub
        assertTrue("Map should contain key 'duplicate'", fieldMap.containsKey("duplicate"));
        Field subDuplicate = fieldMap.get("duplicate");
        assertEquals("The 'duplicate' field should be declared in Sub", Sub.class, subDuplicate.getDeclaringClass());

        // 2. Verify the qualified duplicate comes from Base
        String qualifiedBaseDuplicate = Base.class.getName() + ".duplicate";
        assertTrue("Map should contain qualified key for Base duplicate", fieldMap.containsKey(qualifiedBaseDuplicate));
        Field baseDuplicate = fieldMap.get(qualifiedBaseDuplicate);
        assertEquals("The qualified duplicate field should be declared in Base", Base.class, baseDuplicate.getDeclaringClass());

        // 3. Verify baseField is present and comes from Base
        assertTrue("Map should contain key 'baseField'", fieldMap.containsKey("baseField"));
        Field baseField = fieldMap.get("baseField");
        assertEquals("baseField should be declared in Base", Base.class, baseField.getDeclaringClass());

        // 4. Verify subField is present and comes from Sub
        assertTrue("Map should contain key 'subField'", fieldMap.containsKey("subField"));
        Field subField = fieldMap.get("subField");
        assertEquals("subField should be declared in Sub", Sub.class, subField.getDeclaringClass());
    }
}
