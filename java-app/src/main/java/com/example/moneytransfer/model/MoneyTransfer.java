package com.example.moneytransfer.model;

import java.time.LocalDateTime;

public class MoneyTransfer {
    private Integer id;
    private String senderAccount;
    private String receiverAccount;
    private double amount;
    private String status;
    private LocalDateTime transferDate;

    public MoneyTransfer() {}

    public MoneyTransfer(Integer id, String senderAccount, String receiverAccount,
                         double amount, String status, LocalDateTime transferDate) {
        this.id = id;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.status = status;
        this.transferDate = transferDate;
    }

    public MoneyTransfer(String senderAccount, String receiverAccount, double amount, String status) {
        this(null, senderAccount, receiverAccount, amount, status, LocalDateTime.now());
    }

    public Integer getId() { return id; }
    public String getSenderAccount() { return senderAccount; }
    public String getReceiverAccount() { return receiverAccount; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public LocalDateTime getTransferDate() { return transferDate; }

    public void setId(Integer id) { this.id = id; }
    public void setSenderAccount(String senderAccount) { this.senderAccount = senderAccount; }
    public void setReceiverAccount(String receiverAccount) { this.receiverAccount = receiverAccount; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setStatus(String status) { this.status = status; }
    public void setTransferDate(LocalDateTime transferDate) { this.transferDate = transferDate; }

    @Override
    public String toString() {
        return "MoneyTransfer{" +
                "id=" + id +
                ", senderAccount='" + senderAccount + '\'' +
                ", receiverAccount='" + receiverAccount + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", transferDate=" + transferDate +
                '}';
    }
}
