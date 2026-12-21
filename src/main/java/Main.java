import entities.Group;
import entities.User;
import entities.enums.SplitType;
import service.ExpenseManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

public class Main {
    static void main(String[] args) {
        User user1 = new User("Kartik", "kartik@gmail.com", "1234567890");
        User user2 = new User("Shubham", "shubham@gmail.com", "1234567891");
        User user3 = new User("Ayushi", "ayushi@gmail.com", "1234567892");
        User user4 = new User("Ishita", "ishita@gmail.com", "1234567893");
        User user5 = new User("Poorna", "poorna@gmail.com", "1234567894");


        ExpenseManager expenseManager = new ExpenseManager();
        Group group1 = expenseManager.createGroup("Goa Trip", new ArrayList<>(Arrays.asList(user1, user2, user3)));
        Group group2 = expenseManager.createGroup("Flatmates", new ArrayList<>(Arrays.asList(user3, user4, user5)));

        expenseManager.addBill(
                group1.getId(),
                "Hotels",
                3000L,
                "INR",
                Map.of(user1, Long.parseLong("3000")),
                null,
                SplitType.EQUAL);

        expenseManager.addBill(
                group2.getId(),
                "Grocery",
                500L,
                "INR",
                Map.of(user3, Long.parseLong("500")),
                Map.of(user3, Long.parseLong("120"), user4, Long.parseLong("230"), user5, Long.parseLong("150")),
                SplitType.EXACT);

        expenseManager.addBill(
                group2.getId(),
                "Rent",
                50000L,
                "INR",
                Map.of(user3, Long.parseLong("50000")),
                Map.of(user3, Long.parseLong("45"), user4,Long.parseLong("35"), user5, Long.parseLong("20")),
                SplitType.PERCENTAGE);

        System.out.println("BalanceSheet: " + expenseManager.viewBalanceSheet());

    }
}
