package week9.wednesday;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TryWithResourcesDemo {
    public static void main(String[] args) throws IOException {
        verifyResourceCloses(false);
        verifyResourceCloses(true);
        verifyFileReadAndDelete();
    }

    private static void verifyResourceCloses(boolean throwInBody) {
        FakeResource resource = new FakeResource();
        IllegalStateException expected = new IllegalStateException("Ngoại lệ cố ý trong thân try");
        try (resource) {
            if (throwInBody) {
                throw expected;
            }
        } catch (IllegalStateException exception) {
            if (exception != expected) {
                throw exception;
            }
        }

        if (!resource.closed) {
            throw new AssertionError("close() chưa được gọi");
        }
        String scenario = throwInBody ? "Khi thân try ném ngoại lệ" : "Khi thân try thành công";
        System.out.println(scenario + ": closed=" + resource.closed);
    }

    private static void verifyFileReadAndDelete() throws IOException {
        Path file = Files.createTempFile("week9-bai-a-", ".txt");
        String expected = "Nội dung tệp thử nghiệm";
        String line;
        try {
            Files.writeString(file, expected + "\n");
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                line = reader.readLine();
            }
        } finally {
            // Khối try-with-resources đã kết thúc trước khi xóa tệp.
            Files.delete(file);
        }

        if (!expected.equals(line)) {
            throw new AssertionError("Nội dung đọc được không khớp: " + line);
        }
        System.out.println("Đã đọc đúng nội dung và xóa tệp tạm.");
    }

    private static final class FakeResource implements AutoCloseable {
        private boolean closed;

        @Override
        public void close() {
            closed = true;
        }
    }
}
