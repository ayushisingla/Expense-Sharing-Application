package stategy;

import entities.User;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PercentageSplitStrategy implements SplitStrategy {
    @Override
    public Map<User, Long> calculateSplit(Map<User, Long> splitDetails, Long totalAmount) {
        Objects.requireNonNull(splitDetails, "Split details are required.");
        Objects.requireNonNull(totalAmount, "Total amount is required.");
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }

        BigInteger percentageTotal = BigInteger.ZERO;
        for (Map.Entry<User, Long> entry : splitDetails.entrySet()) {
            Objects.requireNonNull(entry.getKey(), "Split details cannot contain a null user.");
            long percentage = Objects.requireNonNull(entry.getValue(), "Percentage cannot be null.");
            if (percentage < 0) {
                throw new IllegalArgumentException("Percentage cannot be negative.");
            }
            percentageTotal = percentageTotal.add(BigInteger.valueOf(percentage));
        }

        if (!BigInteger.valueOf(100).equals(percentageTotal)) {
            throw new IllegalArgumentException("Bill split percentages must total 100.");
        }
        if (splitDetails.isEmpty()) {
            throw new IllegalArgumentException("At least one user is required for a percentage split.");
        }

        Map<User, Long> splitAmounts = new LinkedHashMap<>();
        List<Map.Entry<User, BigInteger>> fractionalShares = new ArrayList<>();
        long allocated = 0;
        BigInteger total = BigInteger.valueOf(totalAmount);
        BigInteger hundred = BigInteger.valueOf(100);

        for (Map.Entry<User, Long> entry : splitDetails.entrySet()) {
            BigInteger percentage = BigInteger.valueOf(entry.getValue());
            BigInteger[] share = total.multiply(percentage).divideAndRemainder(hundred);
            long wholeAmount = share[0].longValueExact();
            allocated = Math.addExact(allocated, wholeAmount);
            splitAmounts.put(entry.getKey(), wholeAmount);
            fractionalShares.add(Map.entry(entry.getKey(), share[1]));
        }

        long remainder = totalAmount - allocated;
        fractionalShares.sort(Map.Entry.<User, BigInteger>comparingByValue(Comparator.reverseOrder()));
        for (int i = 0; i < remainder; i++) {
            User user = fractionalShares.get(i).getKey();
            splitAmounts.put(user, Math.addExact(splitAmounts.get(user), 1));
        }

        return splitAmounts;
    }
}
