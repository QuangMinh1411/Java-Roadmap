package week10.monday;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class FirstOccurrenceDemo {
    public static void main(String[] args) {
        List<String> codes = List.of("B2", "B1", "B2", "B3");
        Set<String> uniqueCodes = new LinkedHashSet<>();

        for (String code : codes) {
            // Thêm lại mã đã có không thay đổi vị trí xuất hiện đầu tiên.
            uniqueCodes.add(code);
        }

        System.out.println(uniqueCodes);
    }
}
