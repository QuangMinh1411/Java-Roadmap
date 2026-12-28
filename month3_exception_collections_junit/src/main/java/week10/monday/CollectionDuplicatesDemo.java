package week10.monday;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class CollectionDuplicatesDemo {
    public static void main(String[] args) {
        String[] codes = {"B1", "B2", "B1"};
        List<String> list = new ArrayList<>();
        Set<String> set = new HashSet<>();
        Map<String, String> byCode = new HashMap<>();

        for (String code : codes) {
            list.add(code);
            set.add(code);
            // Dữ liệu chỉ có mã: dùng chính mã làm cả khóa và giá trị.
            // put thay giá trị cũ nếu khóa đã tồn tại.
            byCode.put(code, code);
        }

        System.out.println("Loai | Kich thuoc | Du lieu | Chinh sach trung");
        System.out.printf("List | %d | %s | Giu moi lan xuat hien%n",
                list.size(), list);
        // Chỉ sắp xếp bản sao để hiển thị; set và byCode vẫn dùng bảng băm.
        System.out.printf("Set | %d | %s | Bo qua phan tu bang nhau%n",
                set.size(), new TreeSet<>(set));
        System.out.printf("Map | %d | %s | Cung ma: gia tri sau thay gia tri truoc%n",
                byCode.size(), new TreeMap<>(byCode));
    }
}
