package service;

import entities.Bill;
import entities.Group;
import entities.User;
import entities.enums.SplitType;
import lombok.Getter;
import stategy.EqualSplitStrategy;
import stategy.ExactSplitStrategy;
import stategy.PercentageSplitStrategy;
import stategy.SplitStrategy;

import java.util.*;

public class ExpenseManager {
    static List<Group> groups;

    @Getter
    static Map<String, Map<User, Map<User, Long>>> balanceSheet;

    static {
        groups = new ArrayList<>();
        balanceSheet = new HashMap<>();
    }

    public Map<String, Map<User, Map<User, Long>>> viewBalanceSheet() {
        return balanceSheet;
    }

    public Group createGroup(String name, List<User> members) {
        Group group = new Group(name, members);
        groups.add(group);
        return group;
    }

    public void addBill(String groupId, String billName, long totalAmount, String currency, Map<User, Long> paidBy, Map<User, Long> owedBy, SplitType splitType) {
        Group group = groups.stream()
                .filter(currentGroup -> Objects.equals(groupId, currentGroup.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Group not found: " + groupId));

        Objects.requireNonNull(currency, "Currency is required.");
        Objects.requireNonNull(paidBy, "Payer details are required.");
        Objects.requireNonNull(splitType, "Split type is required.");
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative.");
        }

        Map<User, Long> splitDetails;
        if (splitType == SplitType.EQUAL) {
            splitDetails = new LinkedHashMap<>();
            for (User member : group.getMembers()) {
                splitDetails.put(member, 0L);
            }
        } else {
            splitDetails = Objects.requireNonNull(owedBy, "Split details are required.");
        }

        Map<User, Long> userSplitMap = decideStrategy(splitType).calculateSplit(splitDetails, totalAmount);
        if (sumAmounts(paidBy, "Payment") != totalAmount) {
            throw new IllegalArgumentException("Payments must add up to the total bill amount.");
        }
        if (sumAmounts(userSplitMap, "Split") != totalAmount) {
            throw new IllegalArgumentException("Split amounts must add up to the total bill amount.");
        }

        Map<User, Long> net = new HashMap<>();
        paidBy.forEach((user, amount) -> net.merge(user, amount, Math::addExact));
        userSplitMap.forEach((user, share) -> net.merge(user, -share, Math::addExact));

        long netTotal = 0;
        for (long amount : net.values()) {
            netTotal = Math.addExact(netTotal, amount);
        }
        if (netTotal != 0) {
            throw new IllegalArgumentException("Payments and split amounts do not balance.");
        }

        List<User> debtors = net.entrySet().stream()
                .filter(entry -> entry.getValue() < 0)
                .map(Map.Entry::getKey)
                .toList();

        List<User> creditors = net.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .toList();

        Map<User, Map<User, Long>> updatedLedger = copyLedger(balanceSheet.get(currency));
        for (User debtor : debtors) {
            for (User creditor : creditors) {
                long owes = -net.get(debtor);
                long isOwed = net.get(creditor);
                long amount = Math.min(owes, isOwed);

                if (amount > 0) {
                    addNetDebt(updatedLedger, debtor, creditor, amount);
                    net.put(debtor, net.get(debtor) + amount);
                    net.put(creditor, net.get(creditor) - amount);
                }
            }
        }

        if (net.values().stream().anyMatch(amount -> amount != 0)) {
            throw new IllegalStateException("Could not fully settle the bill's net balances.");
        }

        group.addBillsToGroup(new Bill(
                billName,
                totalAmount,
                currency,
                new HashMap<>(paidBy),
                new HashMap<>(userSplitMap),
                splitType));
        balanceSheet.put(currency, updatedLedger);
    }

    private long sumAmounts(Map<User, Long> amounts, String amountType) {
        long sum = 0;
        for (Map.Entry<User, Long> entry : amounts.entrySet()) {
            Objects.requireNonNull(entry.getKey(), amountType + " details cannot contain a null user.");
            long amount = Objects.requireNonNull(entry.getValue(), amountType + " amount cannot be null.");
            if (amount < 0) {
                throw new IllegalArgumentException(amountType + " amount cannot be negative.");
            }
            sum = Math.addExact(sum, amount);
        }
        return sum;
    }

    private Map<User, Map<User, Long>> copyLedger(Map<User, Map<User, Long>> ledger) {
        Map<User, Map<User, Long>> copy = new HashMap<>();
        if (ledger != null) {
            ledger.forEach((user, debts) -> copy.put(user, new HashMap<>(debts)));
        }
        return copy;
    }

    private void addNetDebt(Map<User, Map<User, Long>> ledger, User debtor, User creditor, long amount) {
        Map<User, Long> reverseDebts = ledger.get(creditor);
        if (reverseDebts != null) {
            long reverseAmount = reverseDebts.getOrDefault(debtor, 0L);
            long offset = Math.min(amount, reverseAmount);
            if (offset > 0) {
                if (offset == reverseAmount) {
                    reverseDebts.remove(debtor);
                    if (reverseDebts.isEmpty()) {
                        ledger.remove(creditor);
                    }
                } else {
                    reverseDebts.put(debtor, reverseAmount - offset);
                }
                amount -= offset;
            }
        }

        if (amount > 0) {
            ledger.computeIfAbsent(debtor, user -> new HashMap<>())
                    .merge(creditor, amount, Math::addExact);
        }
    }
    
    public SplitStrategy decideStrategy(SplitType splitType) {
        Objects.requireNonNull(splitType, "Split type is required.");
        if (splitType == SplitType.EQUAL) {
            return new EqualSplitStrategy();
        }
        if (splitType == SplitType.EXACT) {
            return new ExactSplitStrategy();
        }
        return new PercentageSplitStrategy();
    } 
}
