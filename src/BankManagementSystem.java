import java.util.ArrayList;
import java.util.Date;

abstract class Person {
    private int id;
    private String name;    
    private String phone;

    public Person(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }

    public abstract void printInfo();
}

class Branch {
    private int branchId;
    private String name;

    public Branch(int branchId, String name) {
        this.branchId = branchId;
        this.name = name;
    }

    public int getBranchId() { return branchId; }
    public String getName() { return name; }
}

class Customer extends Person {
    private String email;
    private ArrayList<Account> accounts = new ArrayList<>();

    public Customer(int id, String name, String phone, String email) {
        super(id, name, phone);
        this.email = email;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public void addAccount(Account acc) { accounts.add(acc); }
    public ArrayList<Account> getAccounts() { return accounts; }

    @Override
    public void printInfo() {
        System.out.println("ID: " + getId() + " | Customer: " + getName() +
                " | Phone: " + getPhone() + " | Email: " + email);
    }
}

class Employee extends Person {
    private String position;
    private Branch branch;

    public Employee(int id, String name, String phone, String position, Branch branch) {
        super(id, name, phone);
        this.position = position;
        this.branch = branch;
    }

    @Override
    public void printInfo() {
        System.out.println("Employee: " + getName() + " | Position: " + position + " | Branch: " + branch.getName());
    }
}

class ExternalCustomer extends Person {
    private String bankName;
    private String iban;

    public ExternalCustomer(int id, String name, String phone, String bankName, String iban) {
        super(id, name, phone);
        this.bankName = bankName;
        this.iban = iban;
    }

    @Override
    public void printInfo() {
        System.out.println("External Customer: " + getName() + " | Bank: " + bankName);
    }
}

class Account {
    private int accountId;
    private String accountNumber;
    private double balance;
    private Customer customer;
    private Branch branch;

    public Account(int accountId, String accountNumber, double balance, Customer customer, Branch branch) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.customer = customer;
        this.branch = branch;
    }

    public double getBalance() { return balance; }
    public String getAccountNumber() { return accountNumber; }

    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }

    public void withdraw(double amount) throws Exception {
        if (amount > balance) {
            throw new Exception("Insufficient Balance!");
        }
        balance -= amount;
    }
}

class BankCard {
    private int cardId;
    private String cardNumber;
    private Account account;

    public BankCard(int cardId, String cardNumber, Account account) {
        this.cardId = cardId;
        this.cardNumber = cardNumber;
        this.account = account;
    }

    public String getCardNumber() { return cardNumber; }
}

class Transaction {
    private int transId;
    private String type;
    private double amount;
    private Date date;
    private Account account;

    public Transaction(int transId, String type, double amount, Account account) {
        this.transId = transId;
        this.type = type;
        this.amount = amount;
        this.account = account;
        this.date = new Date();
    }

    public void printReceipt() {
        System.out.println("Transaction: " + type + " | Amount: " + amount + " | Account: " + account.getAccountNumber());
    }
}

// ==========================================
// هيكل البيانات: Singly Linked List للعملاء
// ==========================================
class CustomerNode {
    Customer data;
    CustomerNode next;

    public CustomerNode(Customer data) {
        this.data = data;
        this.next = null;
    }
}

class CustomerLinkedList {
    private CustomerNode head;

    // 1. الإضافة (Add)
    public void addCustomer(Customer customer) {
        CustomerNode newNode = new CustomerNode(customer);
        if (head == null) {
            head = newNode;
            return;
        }
        CustomerNode current = head;
        while (current.next != null) {
            current = current.next;
        }
        current.next = newNode;
    }

    // 2. العرض (Display)
    public void displayCustomers() {
        if (head == null) {
            System.out.println("No customers found.");
            return;
        }
        CustomerNode current = head;
        while (current != null) {
            current.data.printInfo();
            for (Account acc : current.data.getAccounts()) {
                System.out.println("   -> Account: " + acc.getAccountNumber() + " | Balance: " + acc.getBalance());
            }
            current = current.next;
        }
    }

    // 3. البحث (Search)
    public Customer searchCustomerById(int id) {
        CustomerNode current = head;
        while (current != null) {
            if (current.data.getId() == id) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    // 4. التعديل (Update)
    public boolean updateCustomerContact(int id, String newPhone, String newEmail) {
        Customer found = searchCustomerById(id);
        if (found != null) {
            found.setPhone(newPhone);
            found.setEmail(newEmail);
            return true;
        }
        return false;
    }

    // 5. الحذف (Delete)
    public boolean deleteCustomerById(int id) {
        if (head == null) return false;

        if (head.data.getId() == id) {
            head = head.next;
            return true;
        }

        CustomerNode current = head;
        while (current.next != null && current.next.data.getId() != id) {
            current = current.next;
        }

        if (current.next == null) return false;

        current.next = current.next.next;
        return true;
    }

    // 6. خوارزمية ترتيب بسيطة (Bubble Sort حسب الاسم)
    public void sortCustomersByName() {
        if (head == null || head.next == null) return;

        boolean swapped;
        do {
            swapped = false;
            CustomerNode current = head;
            while (current.next != null) {
                if (current.data.getName().compareToIgnoreCase(current.next.data.getName()) > 0) {
                    Customer temp = current.data;
                    current.data = current.next.data;
                    current.next.data = temp;
                    swapped = true;
                }
                current = current.next;
            }
        } while (swapped);
    }
}

public class BankManagementSystem {
    public static void main(String[] args) {
        try {
            Branch branch = new Branch(1, "Main Branch");
            CustomerLinkedList customerList = new CustomerLinkedList();

            Customer c1 = new Customer(201, "Mohammed", "771111111", "m@email.com");
            c1.addAccount(new Account(1, "ACC-1001", 5000.0, c1, branch));

            Customer c2 = new Customer(202, "Sara", "772222222", "sara@email.com");
            c2.addAccount(new Account(2, "ACC-1002", 8500.0, c2, branch));

            Customer c3 = new Customer(203, "Ali", "773333333", "ali@email.com");
            c3.addAccount(new Account(3, "ACC-1003", 3200.0, c3, branch));

            // الإضافة
            customerList.addCustomer(c1);
            customerList.addCustomer(c2);
            customerList.addCustomer(c3);

            System.out.println("=== All Customers ===");
            customerList.displayCustomers();

            // البحث والتعديل
            System.out.println("\n=== Search & Update ID 202 ===");
            boolean updated = customerList.updateCustomerContact(202, "779999999", "sara.new@email.com");
            System.out.println("Updated: " + updated);
            Customer found = customerList.searchCustomerById(202);
            if (found != null) found.printInfo();

            // الترتيب (خوارزمية)
            System.out.println("\n=== Sorted by Name ===");
            customerList.sortCustomersByName();
            customerList.displayCustomers();

            // الحذف
            System.out.println("\n=== Delete ID 201 ===");
            boolean deleted = customerList.deleteCustomerById(201);
            System.out.println("Deleted: " + deleted);
            customerList.displayCustomers();

        } catch (Exception e) {
            System.err.println("Notice: " + e.getMessage());
        }
    }
}
