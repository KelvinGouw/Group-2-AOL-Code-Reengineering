package com.binus.legacystore;

import java.util.Date;
import java.util.List;

abstract class ReportTemplate<T> {
    private final String title;

    ReportTemplate(String title) {
        this.title = title;
    }

    final String generate(List<T> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append(title).append("\n");
        sb.append("====================================================\n");
        sb.append("Generated: ").append(new Date()).append("\n\n");
        appendBody(sb, rows);
        sb.append("====================================================\n");
        return sb.toString();
    }

    protected abstract void appendBody(StringBuilder sb, List<T> rows);
}
