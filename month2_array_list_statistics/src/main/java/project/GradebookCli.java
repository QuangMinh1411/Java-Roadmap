package project;

import java.util.Locale;
import java.util.Scanner;
import week7.thursday.Course;

public final class GradebookCli {
    private final GradebookService book = GradebookFixture.create();
    private GradingPolicy policy = new GradingPolicy.ThreeLevels();

    public static void main(String[] args) {
        GradebookCli cli = new GradebookCli();
        System.out.println("GRADEBOOK | Chính sách ban đầu: ba mức");
        printHelp();
        Scanner input = new Scanner(System.in);
        while (input.hasNextLine()) {
            String line = input.nextLine().strip();
            if (line.equalsIgnoreCase("thoat")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            try {
                cli.execute(line);
            } catch (NumberFormatException e) {
                System.out.println("Lỗi: nhập tín chỉ nguyên hoặc điểm dùng dấu chấm.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private static void printHelp() {
        System.out.println("""
                sv <mã SV> <họ tên>          mon <mã môn> <tín chỉ> <tên môn>
                dk <mã SV> <mã môn>          diem <mã SV> <mã môn> <điểm>
                xem <mã SV>                  tim [từ khóa]
                cacmon                       hang
                policy <ba|tam>              help / thoat""");
    }

    private void execute(String line) {
        String[] parts = line.split("\\s+", 2);
        String args = parts.length == 2 ? parts[1] : "";
        String command = parts[0].toLowerCase(Locale.ROOT);
        if (!args.isEmpty() && (command.equals("hang") || command.equals("cacmon") || command.equals("help"))) {
            throw new IllegalArgumentException("Lệnh " + command + " không nhận tham số.");
        }
        switch (command) {
            case "sv" -> {
                String[] fields = fields(args, 2);
                book.addStudent(fields[0], fields[1]);
                System.out.println("Đã thêm sinh viên " + fields[0]);
            }
            case "mon" -> {
                String[] fields = fields(args, 3);
                book.addCourse(fields[0], fields[2], Integer.parseInt(fields[1]));
                System.out.println("Đã thêm môn " + fields[0]);
            }
            case "dk" -> {
                String[] fields = fields(args, 2);
                book.enroll(fields[0], fields[1]);
                System.out.println("Đã đăng ký " + args);
            }
            case "diem" -> {
                String[] fields = fields(args, 3);
                book.updateScore(fields[0], fields[1], Double.parseDouble(fields[2]));
                System.out.println("Đã ghi điểm " + args);
            }
            case "xem" -> showStudent(args);
            case "tim" -> {
                var matches = book.searchByName(args);
                System.out.println(matches.size() + " kết quả");
                for (Student student : matches) {
                    System.out.println(student.id() + "  " + student.name());
                }
            }
            case "cacmon" -> {
                for (Course course : book.listCourses()) {
                    System.out.printf("%s  %s (%d tín chỉ)%n", course.getCode(), course.getName(), course.getCredits());
                }
            }
            case "hang" -> {
                int position = 1;
                for (var row : book.ranking()) {
                    System.out.printf(Locale.ROOT, "%2d. %s  %.6f  %s%n", position++, row.student().id(),
                            row.average(), row.student().name());
                }
            }
            case "policy" -> {
                policy = switch (args) {
                    case "ba" -> new GradingPolicy.ThreeLevels();
                    case "tam" -> new GradingPolicy.PassFromEight();
                    default -> throw new IllegalArgumentException("Dùng policy ba hoặc policy tam.");
                };
                System.out.println("Đã chọn " + line);
            }
            case "help" -> printHelp();
            default -> throw new IllegalArgumentException("Lệnh không hợp lệ. Gõ help để xem hướng dẫn.");
        }
    }

    private static String[] fields(String args, int count) {
        String[] fields = args.split("\\s+", count);
        if (fields.length != count) {
            throw new IllegalArgumentException("Thiếu tham số. Gõ help để xem hướng dẫn.");
        }
        return fields;
    }

    private void showStudent(String id) {
        Student student = book.findStudent(id);
        System.out.println(student.id() + "  " + student.name());
        for (Enrollment entry : book.enrollmentsOf(id)) {
            String score = entry.score().isPresent() ? Double.toString(entry.score().getAsDouble()) : "chưa có";
            System.out.printf("  %s × %d tín chỉ: %s%n", entry.course().getCode(), entry.course().getCredits(), score);
        }
        var result = book.evaluate(id, policy);
        System.out.printf(Locale.ROOT, "Trung bình: %.6f | Xếp loại: %s%n",
                result.average(), result.classification());
    }
}
