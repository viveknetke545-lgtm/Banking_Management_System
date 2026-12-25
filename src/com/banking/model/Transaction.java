package com.banking.model;

import java.time.LocalDateTime;

public class Transaction {

    private long transactionId;
    private Long senderAccount;
    private Long receiverAccount;
    private String transactionType;
    private double amount;
    private double balanceAfter;
    private LocalDateTime transactionTime;

    public Transaction()
    {
    }

    public Transaction(long transactionId, Long senderAccount, Long receiverAccount, String transactionType, double amount, double balanceAfter, LocalDateTime transactionTime)
    {
        this.transactionId = transactionId;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId()
    {
        return transactionId;
    }

    public void setTransactionId(long transactionId)
    {
        this.transactionId = transactionId;
    }

    public Long getSenderAccount()
    {
        return senderAccount;
    }

    public void setSenderAccount(Long senderAccount)
    {
        this.senderAccount = senderAccount;
    }

    public Long getReceiverAccount()
    {
        return receiverAccount;
    }

    public void setReceiverAccount(Long receiverAccount)
    {
        this.receiverAccount = receiverAccount;
    }

    public String getTransactionType()
    {
        return transactionType;
    }

    public void setTransactionType(String transactionType)
    {
        this.transactionType = transactionType;
    }

    public double getAmount()
    {
        return amount;
    }

    public void setAmount(double amount)
    {
        this.amount = amount;
    }

    public double getBalanceAfter()
    {
        return balanceAfter;
    }

    public void setBalanceAfter(double balanceAfter)
    {
        this.balanceAfter = balanceAfter;
    }

    public LocalDateTime getTransactionTime()
    {
        return transactionTime;
    }

    public void setTransactionTime(LocalDateTime transactionTime)
    {
        this.transactionTime = transactionTime;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId=" + transactionId +
                ", senderAccount=" + senderAccount +
                ", receiverAccount=" + receiverAccount +
                ", transactionType='" + transactionType + '\'' +
                ", amount=" + amount +
                ", balanceAfter=" + balanceAfter +
                ", transactionTime=" + transactionTime +
                '}';
    }
}