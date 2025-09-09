import java.util.*;

abstract class Account {
    private int accountNo;
    private String holderName;
    protected double balance;
    private String openedDate;

    public Account(int accountNo, String holderName, double balance, String openedDate) {
        this.accountNo = accountNo;
        this.holderName = holderName;
        this.balance = balance;
        this.openedDate = openedDate;
    }

    public int getAccountNo() { return accountNo; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    public abstract void withdraw(double amount);

    public void deposit(double amount) {
        balance += amount;
        System.out.println(amount + " deposited. New Balance: " + balance);
    }

    public void transfer(Account toAccount, double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            toAccount.balance += amount;
            System.out.println("Transferred " + amount + " to Account No: " + toAccount.getAccountNo());
        } else {
            System.out.println("Insufficient funds for transfer.");
        }
    }

    public void transfer(Account toAccount, double amount, String remark) {
        transfer(toAccount, amount);
        System.out.println("Remark: " + remark);
    }

    public void miniStatement() {
        System.out.println("Account No: " + accountNo + ", Holder: " + holderName + ", Balance: " + balance);
    }
}
class SavingsAccount extends Account {
    private double interestRate;
    private double minBalance;

    public SavingsAccount(int accountNo, String holderName, double balance, String openedDate, double interestRate, double minBalance) {
        super(accountNo, holderName, balance, openedDate);
        this.interestRate = interestRate;
        this.minBalance = minBalance;
    }

    @Override
    public void withdraw(double amount) {
        if ((balance - amount) >= minBalance) {
            balance -= amount;
            System.out.println(amount + " withdrawn. New Balance: " + balance);
        } else {
            System.out.println("Cannot withdraw. Minimum balance rule.");
        }
    }
}

class CurrentAccount extends Account {
    private double overdraftLimit;
    private double serviceCharge;

    public CurrentAccount(int accountNo, String holderName, double balance, String openedDate, double overdraftLimit, double serviceCharge) {
        super(accountNo, holderName, balance, openedDate);
        this.overdraftLimit = overdraftLimit;
        this.serviceCharge = serviceCharge;
    }

    @Override
    public void withdraw(double amount) {
        if (balance + overdraftLimit >= amount) {
            balance -= amount;
            System.out.println(amount + " withdrawn. New Balance: " + balance);
            if (balance < 0) {
                System.out.println("Overdraft used. Service Charge: " + serviceCharge);
                balance -= serviceCharge;
            }
        } else {
            System.out.println("Withdrawal exceeds overdraft limit.");
        }
    }
}


class BankService {
    private List<Account> accounts = new ArrayList<>();

    public void addAccount(Account acc) {
        accounts.add(acc);
    }

    public void listAccounts() {
        for (Account acc : accounts) {
            acc.miniStatement();
        }
    }

    public Account findAccount(int accNo) {
        for (Account acc : accounts) {
            if (acc.getAccountNo() == accNo) return acc;
        }
        return null;
    }
}


public class BankAppMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankService bank = new BankService();
        int choice;

        do {
            System.out.println("\n1. Create Savings Account\n2. Create Current Account\n3. List Accounts\n4. Deposit\n5. Withdraw\n6. Transfer\n7. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter AccNo, Name, Balance: ");
                    int accNo = sc.nextInt();
                    String name = sc.next();
                    double bal = sc.nextDouble();
                    bank.addAccount(new SavingsAccount(accNo, name, bal, "2025-09-09", 4.5, 1000));
                    break;

                case 2:
                    System.out.print("Enter AccNo, Name, Balance: ");
                    accNo = sc.nextInt();
                    name = sc.next();
                    bal = sc.nextDouble();
                    bank.addAccount(new CurrentAccount(accNo, name, bal, "2025-09-09", 5000, 50));
                    break;

                case 3:
                    bank.listAccounts();
                    break;

                case 4:
                    System.out.print("Enter AccNo and Amount: ");
                    accNo = sc.nextInt();
                    double dep = sc.nextDouble();
                    Account acc = bank.findAccount(accNo);
                    if (acc != null)
 acc.deposit(dep);
                    else 
System.out.println("Account not found.");
                    break;

                case 5:
                    System.out.print("Enter AccNo and Amount: ");
                    accNo = sc.nextInt();
                    double wd = sc.nextDouble();
                    acc = bank.findAccount(accNo);
                    if (acc != null) acc.withdraw(wd);
                    else System.out.println("Account not found.");
                    break;

                case 6:
                    System.out.print("Enter FromAccNo, ToAccNo, Amount: ");
                    int from = sc.nextInt();
                    int to = sc.nextInt();
                    double amt = sc.nextDouble();
                    Account fromAcc = bank.findAccount(from);
                    Account toAcc = bank.findAccount(to);
                    if (fromAcc != null && toAcc != null) fromAcc.transfer(toAcc, amt, "Fund Transfer");
                    else System.out.println("Invalid account numbers.");
                    break;

            }
        } while (choice != 7);

        sc.close();
    }
}
