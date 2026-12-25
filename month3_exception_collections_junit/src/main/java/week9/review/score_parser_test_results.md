# Bài ôn 2 · Kiểm thử `ScoreParser`

## Ca từng đỏ

`acceptsUnicodeWhitespaceAroundScore` truyền `"\u20038.5\u2003"` và kỳ vọng `8.5`. Trước khi sửa, lần chạy 12 ca có đúng 1 lỗi. `Double.parseDouble` từ chối khoảng trắng U+2003 ở hai đầu, khiến `ScoreParser` ném `InvalidScoreException` với nguyên nhân `NumberFormatException`.

Sau khi thêm `String.strip()` trước khi chuyển sang `double`, cả 12 ca đều đạt. `null` vẫn ném `InvalidScoreException`. Chuỗi sai định dạng vẫn giữ `NumberFormatException` làm nguyên nhân. [ScoreParserTest.java](../../../../test/java/week9/tuesday/ScoreParserTest.java) · [ScoreParser.java](../tuesday/ScoreParser.java)

## Chạy lại sau khi sửa

Đã chạy từ thư mục gốc với JDK 21.

```sh
./mvnw -B -pl month2_array_list_statistics,month3_exception_collections_junit test
```

| Bộ kiểm tra | Kết quả |
|---|---|
| JUnit tháng 2 | 2/2 |
| JUnit tháng 3 | 32/32, gồm 12 ca `ScoreParser` |
| M02 `WeightedGradebookChecks` | 15/15 |
| M02 `GradingPolicyChecks` | 6/6 |
| Gradebook `project.GradebookChecks` | 53/53 |
| Gradebook `project.GradebookCliChecks` | 98/98 |
| `week8.thursday.GradebookChecks` | Đạt |
| `GradeStatisticsComparisonTest` | 10/10 |

Các bộ kiểm tra có `main()` được chạy trực tiếp sau Maven.

```sh
(
    m02_classpath=month2_array_list_statistics/target/classes:month2_array_list_statistics/target/test-classes
    for suite in week8.review.WeightedGradebookChecks week8.review.GradingPolicyChecks \
        project.GradebookChecks project.GradebookCliChecks week8.thursday.GradebookChecks \
        week5.tests.GradeStatisticsComparisonTest; do
        java -cp "$m02_classpath" "$suite" || exit 1
    done
)
```
