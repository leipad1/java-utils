import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Java 数据分析工具 - 读取 CSV 文件, 计算统计指标, 输出分析报告
 *
 * 用法: java DataAnalyzer <csv文件路径>
 * 输出: 控制台 + 报告文件
 *
 * 用到的主要知识点:
 *   - NIO Files API (读取文件)
 *   - Stream API (数据流处理)
 *   - Optional (处理空值)
 *   - Lambda 表达式
 *   - Map/List 集合操作
 *   - 异常处理 (try-with-resources)
 *
 * 运行: javac DataAnalyzer.java && java DataAnalyzer sample.csv
 */
public class DataAnalyzer {

    public static void main(String[] args) throws IOException {
        // 1. 参数校验
        if (args.length < 1) {
            System.out.println("用法: java DataAnalyzer <csv文件路径>");
            System.out.println("       java DataAnalyzer --demo    使用内置演示数据");
            return;
        }

        List<String[]> rows;
        if ("--demo".equals(args[0])) {
            rows = generateDemoData();
            System.out.println("[使用内置演示数据: 5000 条订单记录]\n");
        } else {
            // 2. 读取 CSV 文件 (用 NIO 一行行读)
            rows = Files.lines(Path.of(args[0]))
                    .skip(1)                        // 跳过表头
                    .map(line -> line.split(","))    // 按逗号分割
                    .collect(Collectors.toList());
            System.out.println("[读取文件: " + args[0] + "]\n");
        }

        // 3. 数据质量检查
        long emptyCount = rows.stream()
                .filter(r -> r.length < 4 || r[3].trim().isEmpty())
                .count();
        if (emptyCount > 0) {
            System.out.println("[警告] 发现 " + emptyCount + " 行空值或格式异常\n");
        }

        // 4. 核心指标计算 — Stream API + Lambda
        DoubleSummaryStatistics stats = rows.stream()
                .map(r -> Double.parseDouble(r[2].trim()))  // 第3列: 金额
                .mapToDouble(Double::doubleValue)
                .summaryStatistics();                       // 一键算 avg/max/min/sum/count

        // 5. 按分类聚合 (Group By) — 类似 SQL GROUP BY
        Map<String, Double> byCategory = rows.stream()
                .collect(Collectors.groupingBy(
                        r -> r[1].trim(),                       // 第2列: 品类
                        Collectors.summingDouble(r -> Double.parseDouble(r[2].trim()))
                ));

        // 6. 找出 Top 5 品类
        List<Map.Entry<String, Double>> top5 = byCategory.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());

        // 7. 计算日趋势 (按日期汇总)
        Map<String, Double> daily = rows.stream()
                .collect(Collectors.groupingBy(
                        r -> r[0].trim(),                       // 第1列: 日期
                        TreeMap::new,                           // TreeMap 自动排序
                        Collectors.summingDouble(r -> Double.parseDouble(r[2].trim()))
                ));

        // 8. 输出报告
        String report = buildReport(stats, byCategory, top5, daily);
        System.out.println(report);

        // 9. 写报告文件
        Files.writeString(Path.of("analysis_report.txt"), report);
        System.out.println("[报告已保存: analysis_report.txt]");
    }

    /**
     * 生成演示数据 (无需外部文件)
     */
    private static List<String[]> generateDemoData() {
        String[] categories = {"电子", "服装", "食品", "家居", "运动", "图书", "美妆", "数码"};
        String[] dates = {"2024-01-05","2024-01-12","2024-01-19","2024-02-03",
                          "2024-02-15","2024-03-01","2024-03-18","2024-04-07"};
        Random rand = new Random(42);
        List<String[]> data = new ArrayList<>();
        for (int i = 0; i < 5000; i++) {
            String date = dates[rand.nextInt(dates.length)];
            String category = categories[rand.nextInt(categories.length)];
            double amount = Math.round(rand.nextDouble() * 1000 * 100.0) / 100.0;
            String city = (rand.nextBoolean() ? "北京" : "上海");
            data.add(new String[]{date, category, String.valueOf(amount), city});
        }
        return data;
    }

    /**
     * 生成分析报告
     */
    private static String buildReport(DoubleSummaryStatistics stats,
                                       Map<String, Double> byCategory,
                                       List<Map.Entry<String, Double>> top5,
                                       Map<String, Double> daily) {
        StringBuilder sb = new StringBuilder();
        sb.append("=" .repeat(55)).append("\n");
        sb.append("  数据分析报告\n");
        sb.append("=" .repeat(55)).append("\n\n");

        sb.append("[核心指标]\n");
        sb.append(String.format("  总订单数: %d\n", stats.getCount()));
        sb.append(String.format("  总金额:   ¥%.2f\n", stats.getSum()));
        sb.append(String.format("  平均值:   ¥%.2f\n", stats.getAverage()));
        sb.append(String.format("  最大值:   ¥%.2f\n", stats.getMax()));
        sb.append(String.format("  最小值:   ¥%.2f\n\n", stats.getMin()));

        sb.append("[Top 5 品类]\n");
        for (int i = 0; i < top5.size(); i++) {
            sb.append(String.format("  %d. %s  ¥%.2f\n",
                    i + 1, top5.get(i).getKey(), top5.get(i).getValue()));
        }

        sb.append("\n[日趋势]\n");
        daily.forEach((date, total) ->
                sb.append(String.format("  %s  ¥%.2f\n", date, total))
        );

        sb.append("\n[结论]\n");
        String topCategory = top5.get(0).getKey();
        sb.append(String.format("  销售额最高的品类是「%s」，",
                topCategory));
        sb.append(String.format("占总销售额的 %.1f%%。\n",
                top5.get(0).getValue() / stats.getSum() * 100));

        // 找增长趋势
        List<Double> dailyValues = new ArrayList<>(daily.values());
        if (dailyValues.size() >= 2) {
            double first = dailyValues.get(0);
            double last = dailyValues.get(dailyValues.size() - 1);
            double change = (last - first) / first * 100;
            sb.append(String.format("  日销售额从 ¥%.0f 变化到 ¥%.0f (%.1f%%)。\n",
                    first, last, change));
        }

        return sb.toString();
    }
}
