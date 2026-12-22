package week9.wednesday;

import java.io.IOException;

public final class SuppressedExceptionDemo {
    public static void main(String[] args) throws IOException {
        try (FailingResource resource = new FailingResource()) {
            throw new IOException("Lỗi khi xử lý tài nguyên trong thân try");
        } catch (IOException exception) {
            System.err.println("Ngoại lệ chính: " + exception);
            for (Throwable suppressed : exception.getSuppressed()) {
                System.err.println("Ngoại lệ suppressed: " + suppressed);
            }
            throw exception;
        }
    }

    private static final class FailingResource implements AutoCloseable {
        @Override
        public void close() throws IOException {
            throw new IOException("Lỗi khi đóng tài nguyên trong close()");
        }
    }
}
