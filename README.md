# Java 数据分析工具

纯 Java 17 实现，零框架依赖。读取 CSV/演示数据，计算统计指标，输出分析报告。

## 技术点

- **NIO Files API** — 高效读取文件
- **Stream API + Lambda** — 数据流处理和聚合
- **DoubleSummaryStatistics** — 一键算 avg/max/min/sum/count
- **Collectors.groupingBy** — 等价于 SQL GROUP BY
- **TreeMap** — 自动排序的日趋势
- **异常处理** — try-with-resources 自动关闭资源

## 怎么跑

```bash
# 编译
javac -encoding UTF-8 DataAnalyzer.java

# 使用内置演示数据 (5000 条订单)
java DataAnalyzer --demo

# 使用外部 CSV 文件
java DataAnalyzer data.csv
```

## 输出示例

```
=======================================================
  数据分析报告
=======================================================

[核心指标]
  总订单数: 5000
  总金额:   ¥2,504,868.60
  平均值:   ¥500.97

[Top 5 品类]
  1. 家居  ¥333,637.12
  2. 服装  ¥329,820.98
  ...

[日趋势]
  2024-01-05  ¥295,774.12
  ...

[结论]
  销售额最高的品类是「家居」，占总销售额的 13.3%。
```
