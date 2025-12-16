package analyzer;

import model.Metrics;

public interface RiskStrategy {
    boolean isAtRisk(Metrics m);
}
