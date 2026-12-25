package com.banking.model;

public class Customer {
    private long  accountNumber;
    private String customerName;
    private String phoneNumber;
    private String emailAddress;
    private String customerAddress;
    private String password;
    private double accountBalance;

    public Customer(){

    }

    public Customer(long accountNumber,String customerName,String phoneNumber,String emailAddress,String customerAddress,String password,double accountBalance)
    {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
        this.customerAddress = customerAddress;
        this.password = password;
        this.accountBalance = accountBalance;
    }

    public void setAccountNumber(long accountNumber)
    {
        this.accountNumber = accountNumber;
    }

    public void setCustomerName(String customerName)
    {
        this.customerName = customerName;
    }

    public void setPhoneNumber(String phoneNumber)
    {
        this.phoneNumber = phoneNumber;
    }

    public void setEmailAddress(String emailAddress)
    {
        this.emailAddress = emailAddress;
    }

    public void setCustomerAddress(String customerAddress)
    {
        this.customerAddress = customerAddress;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public void setAccountBalance(double accountBalance)
    {
        this.accountBalance = accountBalance;
    }

    public long getAccountNumber()
    {
        return accountNumber;
    }

    public String getCustomerName()
    {
        return customerName;
    }

    public String getPhoneNumber()
    {
        return phoneNumber;
    }

    public String getEmailAddress()
    {
        return emailAddress;
    }

    public String getCustomerAddress()
    {
        return customerAddress;
    }

    public String getPassword()
    {
        return password;
    }

    public double getAccountBalance()
    {
        return accountBalance;
    }

    @Override
    public String toString()
    {
        return "Customer{" +
                "accountNumber=" + accountNumber +
                ", customerName='" + customerName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", emailAddress='" + emailAddress + '\'' +
                ", customerAddress='" + customerAddress + '\'' +
                ", accountBalance=" + accountBalance +
                '}';
    }
}
