package dao;

import java.math.BigDecimal;
import java.sql.Date;

public class Expense {

    private String description;
    private BigDecimal amount;
    private Date expense_date;
    private String category;

    public Expense(String description, BigDecimal amount, Date date, String category) {
        this.description = description;
        this.amount = amount;
        this.expense_date = date;
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getDate() {
        return expense_date;
    }

    public void setDate(Date date) {
        this.expense_date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
