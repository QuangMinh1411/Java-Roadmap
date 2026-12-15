package week8.monday;

import java.util.List;

public class ShapeDemo {
    private static final double AREA_TOLERANCE = 1e-9;

    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(2), new Rectangle(3, 4), new Triangle(3, 4));
        double[] expectedAreas = {4 * Math.PI, 12, 6};
        double totalArea = 0;

        for (int i = 0; i < shapes.size(); i++) {
            Shape shape = shapes.get(i);
            double actualArea = shape.area();
            totalArea += actualArea;
            double expectedArea = expectedAreas[i];
            if (!(Math.abs(actualArea - expectedArea) <= AREA_TOLERANCE)) {
                throw new AssertionError("Expected area " + expectedArea + ", got " + actualArea);
            }
            System.out.println(shape.getClass().getSimpleName() + " area = " + actualArea);
        }
        System.out.println("Total area = " + totalArea);
        checkTriangleRejectsZeroHeight();
    }

    private static void checkTriangleRejectsZeroHeight() {
        try {
            new Triangle(3, 0);
        } catch (IllegalArgumentException expected) {
            System.out.println("Triangle with zero height rejected");
            return;
        }
        throw new AssertionError("Triangle must reject zero height");
    }

    abstract static class Shape {
        abstract double area();
    }

    static final class Circle extends Shape {
        private final double radius;

        Circle(double radius) {
            this.radius = requirePositiveDimension(radius, "radius");
        }

        @Override
        double area() {
            return Math.PI * radius * radius;
        }
    }

    static final class Rectangle extends Shape {
        private final double width;
        private final double height;

        Rectangle(double width, double height) {
            this.width = requirePositiveDimension(width, "width");
            this.height = requirePositiveDimension(height, "height");
        }

        @Override
        double area() {
            return width * height;
        }
    }

    static final class Triangle extends Shape {
        private final double base;
        private final double height;

        Triangle(double base, double height) {
            this.base = requirePositiveDimension(base, "base");
            this.height = requirePositiveDimension(height, "height");
        }

        @Override
        double area() {
            return base * height / 2;
        }
    }

    private static double requirePositiveDimension(double value, String name) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(name + " must be finite and greater than zero");
        }
        return value;
    }
}
