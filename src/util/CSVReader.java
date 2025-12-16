package util;

import java.io.*;
import java.util.*;

public class CSVReader {

    public static Map<String, String[]> read(String fileName) throws Exception {
        Map<String, String[]> map = new HashMap<>();
        BufferedReader br = null;

        // First try: Project root folder
        File file = new File(fileName);
        if (file.exists()) {
            br = new BufferedReader(new FileReader(file));
        } else {
            // Second try: src folder
            InputStream is = CSVReader.class.getResourceAsStream("/" + fileName);
            if (is != null) {
                br = new BufferedReader(new InputStreamReader(is));
            } else {
                throw new FileNotFoundException(fileName + " not found in project root or src folder.");
            }
        }

        String line;
        br.readLine(); // skip header
        while ((line = br.readLine()) != null) {
            String[] data = line.split(",");
            map.put(data[0], data);
        }

        br.close();
        return map;
    }
}
