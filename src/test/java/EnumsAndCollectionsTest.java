

import org.example.generator.Generator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EnumsAndCollectionsTest {

    private final Generator generator = new Generator();

    enum Color { RED, GREEN, BLUE }

    @Test
    void enum_returnsConstant() throws Exception {
        Object result = generator.generateValueOfType(Color.class);
        assertInstanceOf(Color.class, result);
    }

    @Test
    void list_returnsNonEmptyList() throws Exception {
        Object result = generator.generateValueOfType(List.class);
        assertInstanceOf(List.class, result);
        List<?> list = (List<?>) result;
        assertFalse(list.isEmpty());
        for (Object o : list) assertNotNull(o);
    }

    @Test
    void map_returnsNonEmptyMap() throws Exception {
        Object result = generator.generateValueOfType(Map.class);
        assertInstanceOf(Map.class, result);
        Map<?, ?> map = (Map<?, ?>) result;
        assertFalse(map.isEmpty());
        for (Map.Entry<?, ?> e : map.entrySet()) {
            assertNotNull(e.getKey());
            assertNotNull(e.getValue());
        }
    }
}