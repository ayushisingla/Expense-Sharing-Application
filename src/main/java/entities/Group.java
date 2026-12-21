package entities;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Group {
    @Getter
    private String id;
    @Getter
    private String name;
    @Getter
    private List<User> members;
    private List<Bill> bills;

    public Group(String name, List<User> members) {
        this.id = "groupId_" + new Random().nextInt();
        this.name = name;
        this.members = members;
        this.bills = new ArrayList<>();
    }

    public void addBillsToGroup(Bill bill) {
        this.bills.add(bill);
    }

    @Override
    public String toString() {
        return "Group{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", members=" + members +
                ", bills=" + bills +
                '}';
    }
}
