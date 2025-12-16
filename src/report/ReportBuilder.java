package report;

public class ReportBuilder {
    private String content = "";

    public ReportBuilder addLine(String line) {
        content += line + "\n";
        return this;
    }

    public String build() {
        return content;
    }
}
