package week8.thursday;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class GradebookChecks {
    public static void main(String[] args) throws NoSuchMethodException {
        Gradebook gradebook = new Gradebook();
        expectThrows(IllegalStateException.class, gradebook::average);

        gradebook.addScore(0.0);
        gradebook.addScore(8.75);
        gradebook.addScore(10.0);
        checkAverage(gradebook, 6.25);

        for (double invalidScore : new double[]{11.0, -1.0, Double.NaN,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}) {
            expectThrows(IllegalArgumentException.class, () -> gradebook.addScore(invalidScore));
            checkAverage(gradebook, 6.25);
        }

        Set<Method> publicMethods = Arrays.stream(Gradebook.class.getMethods())
                .filter(method -> method.getDeclaringClass() != Object.class)
                .collect(Collectors.toSet());
        Set<Method> allowedMethods = Set.of(Gradebook.class.getMethod("addScore", double.class),
                Gradebook.class.getMethod("average"));
        if (!publicMethods.equals(allowedMethods) || Gradebook.class.getFields().length != 0) {
            throw new AssertionError("Gradebook chỉ được công khai addScore và average.");
        }

        System.out.println("Đạt các kiểm tra về điểm, trung bình và API công khai.");
    }

    private static void checkAverage(Gradebook gradebook, double expected) {
        double actual = gradebook.average();
        if (actual != expected) {
            throw new AssertionError("Trung bình mong đợi là " + expected + ", thực tế là " + actual);
        }
    }

    private static void expectThrows(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }
            throw exception;
        }
        throw new AssertionError("Phải ném " + expected.getSimpleName());
    }
}
