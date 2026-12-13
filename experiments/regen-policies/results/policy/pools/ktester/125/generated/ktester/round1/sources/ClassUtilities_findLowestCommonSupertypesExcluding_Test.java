import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypesExcluding_Test {

    /**
     * Simple inner class used in potential tests. It implements two marker interfaces
     * that are commonly excluded by {@code findLowestCommonSupertypesExcluding}.
     */
    class B implements Serializable, Cloneable {
    }
}
