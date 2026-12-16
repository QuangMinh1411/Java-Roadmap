package week8.review.Fourth_ex;

public final class OverloadOverrideDemo {
    public static void main(String[] args) {
        Child child = new Child();
        Parent parent = child;

        System.out.println("""
                Dự đoán
                parent.describe("Java")          → Child.describe(Object)
                child.describe("Java")           → Child.describe(String)
                child.describe((Object) "Java")  → Child.describe(Object)
                """);

        System.out.println("Kết quả thực tế");
        check("parent.describe(\"Java\")", "Child.describe(Object)", parent.describe("Java"));
        check("child.describe(\"Java\")", "Child.describe(String)", child.describe("Java"));
        check("child.describe((Object) \"Java\")", "Child.describe(Object)", child.describe((Object) "Java"));
    }

    private static void check(String call, String expected, String actual) {
        System.out.println(call + " → " + actual);
        if (!expected.equals(actual)) {
            throw new AssertionError(call + " dự đoán " + expected + " nhưng thực tế gọi " + actual);
        }
    }

    static class Parent {
        String describe(Object value) {
            return "Parent.describe(Object)";
        }
    }

    static final class Child extends Parent {
        @Override
        String describe(Object value) {
            return "Child.describe(Object)";
        }

        String describe(String value) {
            return "Child.describe(String)";
        }
    }
}
