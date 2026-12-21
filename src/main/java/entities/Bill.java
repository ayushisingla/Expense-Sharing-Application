package entities;

import entities.enums.SplitType;
import lombok.AllArgsConstructor;

import java.util.Map;

@AllArgsConstructor
public class Bill {
    private String name;
    private Long totalAmount;
    private String currency;
    private Map<User, Long> paidBy;
    private Map<User, Long> owedBy;
    private SplitType splitType;

    @Override
    public String toString() {
        return "Bill{" +
                "name='" + name + '\'' +
                ", totalAmount=" + totalAmount +
                ", currency='" + currency + '\'' +
                ", paidBy=" + paidBy +
                ", owedBy=" + owedBy +
                ", splitType=" + splitType +
                '}';
    }
}
