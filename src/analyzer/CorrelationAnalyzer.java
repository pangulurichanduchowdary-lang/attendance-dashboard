package analyzer;

import java.util.*;
import model.*;

public class CorrelationAnalyzer implements Analyzer {

    @Override
    public double analyze(Map<Student, Metrics> data) {
        int n = data.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0, sumY2 = 0;

        for (Metrics m : data.values()) {
            double x = m.attendancePercent;
            double y = m.marks;

            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
            sumY2 += y * y;
        }

        return (n * sumXY - sumX * sumY) /
               Math.sqrt((n * sumX2 - sumX * sumX) *
                         (n * sumY2 - sumY * sumY));
    }
}
