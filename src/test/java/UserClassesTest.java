
import org.example.classes.*;
import org.example.generator.GenerationException;
import org.example.generator.Generator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import org.example.classes.BinaryTreeNode;
import org.example.classes.Rectangle;
import org.example.classes.Shape;
import org.example.classes.Triangle;

class UserClassesTest {

    private final Generator generator = new Generator();

    @Test
    void rectangle_isGenerated() throws Exception {
        Object result = generator.generateValueOfType(Rectangle.class);
        assertInstanceOf(Rectangle.class, result);
    }

    @Test
    void triangle_isGenerated() throws Exception {
        Object result = generator.generateValueOfType(Triangle.class);
        assertInstanceOf(Triangle.class, result);
    }

    @Test
    void shape_returnsImplementation() throws Exception {
        Object result = generator.generateValueOfType(Shape.class);
        assertNotNull(result);
        assertInstanceOf(Shape.class, result);
        assertTrue(Shape.class.isAssignableFrom(result.getClass()));
    }


    @Test
    void recursiveClass_throwsGenerationException() {
        assertThrows(GenerationException.class,
                () -> generator.generateValueOfType(RecursiveClass.class));
    }

    @Test
    void binaryTreeNode_throwsGenerationException() {
        assertThrows(GenerationException.class,
                () -> generator.generateValueOfType(BinaryTreeNode.class));
    }

    @Test
    void validatedTriangle_satisfiesInequality() throws Exception {
        for (int i = 0; i < 50; i++) {
            Object result = generator.generateValueOfType(Triangle.class);
            Triangle t = (Triangle) result;
            double a = t.getSideA(), b = t.getSideB(), c = t.getSideC();
            assertTrue(a > 0 && b > 0 && c > 0);
            assertTrue(a + b > c && a + c > b && b + c > a,
                    "not a triangle: " + a + ", " + b + ", " + c);
        }
    }

    @Test
    void validatedRectangle_hasPositiveDimensions() throws Exception {
        for (int i = 0; i < 50; i++) {
            Rectangle r = (Rectangle) generator.generateValueOfType(Rectangle.class);
            assertTrue(r.getLength() > 0.0 && r.getWidth() > 0.0);
        }
    }

    @Test
    void void_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generateValueOfType(void.class));
    }
}