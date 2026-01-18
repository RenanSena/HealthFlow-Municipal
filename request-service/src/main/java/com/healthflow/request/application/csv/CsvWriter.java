package com.healthflow.request.application.csv;

public final class CsvWriter {

  private CsvWriter() {}

  public static String escape(String value) {
    if (value == null) {
      return "";
    }
    if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }

  public static String line(String... columns) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < columns.length; i++) {
      if (i > 0) {
        sb.append(",");
      }
      sb.append(escape(columns[i]));
    }
    sb.append("\n");
    return sb.toString();
  }
}
