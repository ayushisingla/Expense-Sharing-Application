package stategy;

import entities.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class EqualSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Long> calculateSplit(Map<User, Long> splitDetails, Long totalAmount) {
        Objects.requireNonNull(splitDetails, "Split details are required.");
        Objects.requireNonNull(totalAmount, "Total amount is required.");
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }
        if (splitDetails.isEmpty()) {
            throw new IllegalArgumentException("At least one user is required for an equal split.");
        }

        Map<User, Long> splitExpense = new HashMap<>();
        int members = splitDetails.size();
        long amount = totalAmount / members;
        long remainder = totalAmount % members;

        Set<User> users = splitDetails.keySet();
        for (User user : users) {
            Objects.requireNonNull(user, "Split details cannot contain a null user.");
            splitExpense.put(user, amount);
        }

        for (User user : users) {
            if (remainder == 0) {
                break;
            }
            splitExpense.put(user, splitExpense.get(user) + 1);
            remainder--;
        }

        return splitExpense;
    }
}
