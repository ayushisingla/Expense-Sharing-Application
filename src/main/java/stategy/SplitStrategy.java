package stategy;

import entities.User;

import java.util.Map;

public interface SplitStrategy {
    Map<User, Long> calculateSplit(Map<User, Long> splitDetails, Long totalAmount);
}
