package util;

import java.io.FileWriter;
import java.util.List;

public class CSVWriter {
    public static void write(String file, List<String> lines) throws Exception {
        FileWriter fw = new FileWriter(file);
        for (String line : lines) {
            fw.write(line + "\n");
        }
        fw.close();
    }
}
