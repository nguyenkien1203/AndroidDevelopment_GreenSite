package Model;

import java.util.Date;

public class Report {
    private String reportId;
    private User owner;
    private String description;
    private Double amount;
    private Date createdDate;

    public Report(String reportId, User owner, String description, Double amount, Date createdDate) {
        this.reportId = reportId;
        this.owner = owner;
        this.description = description;
        this.amount = amount;
        this.createdDate = createdDate;
    }

    public Report() {
    }

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
}
