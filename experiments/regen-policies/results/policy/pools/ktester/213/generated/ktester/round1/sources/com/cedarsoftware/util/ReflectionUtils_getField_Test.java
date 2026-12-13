import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_getField_Test {

    class Sample {

        private int answer = 42;
    }

    class Parent {

        protected String name = "parent";
    }

    class Child extends Parent {
    }

    class Empty {
    }

    class Dummy {
    }

    class CacheDemo {

        public long id;
    }

//     class Sample {

        private int answer = 42;
    }

//     class Parent {

        protected String name = "parent";
    }

//     class Child extends Parent {
    }

//     class Empty {
    }

//     class Dummy {
    }

//     class CacheDemo {

        public long id;
    }

    /**
     * Simple class with both public and private instance fields.
     */
    static class SimpleClass {

        public int publicInt = 1;

        private String privateString = "secret";
    }

    /**
     * Base class used for inheritance tests.
     */
    static class BaseClass {

        protected int baseProtected = 10;
    }

    /**
     * Subclass that extends {@link BaseClass}.
     */
    static class SubClass extends BaseClass {

        public double subPublic = 3.14;
    }

    /**
     * Class containing a static field.
     */
    static class StaticHolder {

        public static final String STATIC_VALUE = "static";
    }

    /**
     * Superclass with a field that will be hidden by the subclass.
     */
    static class CollisionSuper {

        public String value = "super";
    }

    /**
     * Subclass that hides the {@code value} field of its superclass.
     */
    static class CollisionSub extends CollisionSuper {

        public String value = "sub";
    }

    /**
     * Class with a package‑private field (default visibility).
     */
    static class PackageClass {

        String packagePrivateField = "pkg";
    }

//     class Sample {

        private int answer = 42;
    }

//     class Parent {

        protected String name = "parent";
    }

//     class Child extends Parent {
    }

//     class Empty {
    }

//     class Dummy {
    }

//     class CacheDemo {

        public long id;
    }

    /**
     * Clears the internal field cache before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The cache expects a Map<? super FieldNameCacheKey, Field>.  A plain ConcurrentHashMap works.
//         ReflectionUtils.setFieldCache(new ConcurrentHashMap<>());
    }

//     @Test
//     void shouldReturnDeclaredFieldFromSameClass() {
//         // GIVEN
//         class Sample {
// 
//             private int answer = 42;
//         }
//         Field field = ReflectionUtils.getField(Sample.class, "answer");
//         // THEN
//         assertNotNull(field, "Field should be found");
//         assertEquals("answer", field.getName());
//         assertEquals(int.class, field.getType());
//     }

//     @Test
//     void shouldReturnInheritedFieldFromSuperclass() {
//         // GIVEN
//         class Parent {
// 
//             protected String name = "parent";
//         }
//         class Child extends Parent {
//         }
//         Field field = ReflectionUtils.getField(Child.class, "name");
//         // THEN
//         assertNotNull(field, "Inherited field should be found");
//         assertEquals("name", field.getName());
//         assertEquals(String.class, field.getType());
//         // Verify that the declaring class is the superclass, not the child.
//         assertEquals(Parent.class, field.getDeclaringClass());
//     }

//     @Test
//     void shouldReturnNullWhenFieldDoesNotExist() {
//         // GIVEN
//         class Empty {
//         }
//         Field field = ReflectionUtils.getField(Empty.class, "nonExistent");
//         // THEN
//         assertNull(field, "Non‑existent field should return null");
//     }

//     @Test
//     void shouldThrowWhenClassIsNull() {
//         // GIVEN
//         String fieldName = "any";
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(null, fieldName), "Null class argument should cause IllegalArgumentException");
//         assertEquals("class cannot be null", ex.getMessage());
//     }

//     @Test
//     void shouldThrowWhenFieldNameIsNull() {
//         // GIVEN
//         class Dummy {
//         }
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getField(Dummy.class, null), "Null fieldName argument should cause IllegalArgumentException");
//         assertEquals("fieldName cannot be null", ex.getMessage());
//     }

//     @Test
//     void shouldCacheFieldInstance() {
//         // GIVEN
//         class CacheDemo {
// 
//             public long id;
//         }
//         Field first = ReflectionUtils.getField(CacheDemo.class, "id");
//         // WHEN - second call should retrieve the same instance from the cache
//         Field second = ReflectionUtils.getField(CacheDemo.class, "id");
//         // THEN
//         assertNotNull(first);
//         assertNotNull(second);
//         assertSame(first, second, "Subsequent calls should return the same Field instance from the cache");
//     }

//     @Test
//     void shouldRetrievePublicFieldDirectly() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.SimpleClass.class, "publicInt");
//         // THEN
//         assertNotNull(field, "Public field should be found");
//         assertEquals("publicInt", field.getName());
//         assertEquals(int.class, field.getType());
//         assertEquals(ReflectionUtils_getField_Test.SimpleClass.class, field.getDeclaringClass());
//     }

//     @Test
//     void shouldRetrievePrivateFieldDirectly() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.SimpleClass.class, "privateString");
//         // THEN
//         assertNotNull(field, "Private field should be found");
//         assertEquals("privateString", field.getName());
//         assertEquals(String.class, field.getType());
//         assertEquals(ReflectionUtils_getField_Test.SimpleClass.class, field.getDeclaringClass());
//         // The field should be made accessible by ReflectionUtils (or at least be retrievable)
//         assertTrue(field.canAccess(null) || !field.isAccessible(), "Field accessibility is not required for retrieval, but it should be obtainable");
//     }

//     @Test
//     void shouldRetrieveProtectedFieldFromSuperclass() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.SubClass.class, "baseProtected");
//         // THEN
//         assertNotNull(field, "Protected field from superclass should be found");
//         assertEquals("baseProtected", field.getName());
//         assertEquals(int.class, field.getType());
//         assertEquals(ReflectionUtils_getField_Test.BaseClass.class, field.getDeclaringClass());
//     }

//     @Test
//     void shouldRetrievePublicFieldDeclaredInSubclass() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.SubClass.class, "subPublic");
//         // THEN
//         assertNotNull(field, "Public field declared in subclass should be found");
//         assertEquals("subPublic", field.getName());
//         assertEquals(double.class, field.getType());
//         assertEquals(ReflectionUtils_getField_Test.SubClass.class, field.getDeclaringClass());
//     }

//     @Test
//     void shouldReturnStaticFieldWhenNameMatches() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.StaticHolder.class, "STATIC_VALUE");
//         // THEN
//         assertNotNull(field, "Static field should be returned when name matches");
//         assertEquals("STATIC_VALUE", field.getName());
//         assertEquals(String.class, field.getType());
//         assertTrue(Modifier.isStatic(field.getModifiers()), "Field must be static");
//     }

//     @Test
//     void shouldFindEnumSyntheticValuesField() {
//         // WHEN
//         Field field = ReflectionUtils.getField(SampleEnum.class, "ENUM$VALUES");
//         // THEN
//         assertNotNull(field, "Synthetic enum field ENUM$VALUES should be found");
//         assertEquals("ENUM$VALUES", field.getName());
//         // The type is an array of the enum itself
//         assertTrue(field.getType().isArray(), "ENUM$VALUES should be an array type");
//         assertEquals(SampleEnum[].class, field.getType());
//     }

//     @Test
//     void shouldFindEnumOrdinalFieldFromjavaLangEnum() {
//         // WHEN
//         Field field = ReflectionUtils.getField(SampleEnum.class, "ordinal");
//         // THEN
//         assertNotNull(field, "Ordinal field should be found (declared in java.lang.Enum)");
//         assertEquals("ordinal", field.getName());
//         assertEquals(int.class, field.getType());
//         assertEquals(Enum.class, field.getDeclaringClass(), "ordinal is declared in java.lang.Enum");
//     }

//     @Test
//     void shouldPreferSubclassFieldWhenNamesCollide() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.CollisionSub.class, "value");
//         // THEN
//         assertNotNull(field, "Field should be found despite name collision");
//         assertEquals("value", field.getName());
//         assertEquals(ReflectionUtils_getField_Test.CollisionSub.class, field.getDeclaringClass(), "Subclass field should hide the superclass field");
//     }

//     @Test
//     void shouldReuseCacheForEnumFieldLookup() {
//         // First call populates cache
//         Field first = ReflectionUtils.getField(SampleEnum.class, "ENUM$VALUES");
//         // Second call should hit the cache
//         Field second = ReflectionUtils.getField(SampleEnum.class, "ENUM$VALUES");
//         assertSame(first, second, "Repeated lookup should return the same cached Field instance");
//     }

//     @Test
//     void shouldRetrievePackagePrivateField() {
//         // WHEN
//         Field field = ReflectionUtils.getField(ReflectionUtils_getField_Test.PackageClass.class, "packagePrivateField");
//         // THEN
//         assertNotNull(field, "Package‑private field should be retrievable");
//         assertEquals("packagePrivateField", field.getName());
//         assertEquals(String.class, field.getType());
//         assertEquals(ReflectionUtils_getField_Test.PackageClass.class, field.getDeclaringClass());
//     }
}