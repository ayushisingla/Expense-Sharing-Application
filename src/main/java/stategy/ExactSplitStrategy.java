package stategy;

import entities.User;

import java.util.Map;
import java.util.Objects;

public class ExactSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Long> calculateSplit(Map<User, Long> splitDetails, Long totalAmount) {
        Objects.requireNonNull(splitDetails, "Split details are required.");
        Objects.requireNonNull(totalAmount, "Total amount is required.");
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }
        // In this case, split is already done by user, we just need to validate
        long billAmount = 0;
        for (Map.Entry<User, Long> entry : splitDetails.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "Split details cannot contain a null user.");
            long amount = Objects.requireNonNull(entry.getValue(), "Split amount cannot be null.");
            if (amount < 0) {
                throw new IllegalArgumentException("Split amount cannot be negative.");
            }
            billAmount = Math.addExact(billAmount, amount);
        }

        if (totalAmount == billAmount) {
            return splitDetails;
        }
        throw new IllegalArgumentException("Bill amount does not match the total of the split amounts.");
    }
}
