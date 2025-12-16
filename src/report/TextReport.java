package report;

import java.io.FileWriter;

public class TextReport extends AbstractReport {

    private String content;
    private String fileName;

    public TextReport(String content, String fileName) {
        this.content = content;
        this.fileName = fileName;
    }

    @Override
    public void generate() {
        try (FileWriter fw = new FileWriter(fileName)) {
            fw.write(content);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
