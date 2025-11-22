import java.io.*;
import java.util.HashMap;
import java.util.Scanner;

public class BankManager {
    private HashMap<String, BankAccount> accounts = new HashMap<>();
    private Scanner sc = new Scanner(System.in);
    private final String DATA_FOLDER = "data";
    private final String FILE_NAME = DATA_FOLDER + "/accounts.dat";

    public BankManager() {
        File folder = new File(DATA_FOLDER);
        if(!folder.exists()) folder.mkdir();
        loadAccounts();
    }

    private void saveAccounts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(accounts);
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadAccounts() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            accounts = (HashMap<String, BankAccount>) ois.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("No saved accounts found, starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    private void addAccount() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine();
        if(accounts.containsKey(accNo)) {
            System.out.println("Account already exists!");
            return;
        }

        System.out.print("Enter account holder name: ");
        String name = sc.nextLine();
        System.out.print("Enter initial balance: ");
        double balance = sc.nextDouble();
        sc.nextLine();

        BankAccount account = new BankAccount(accNo, name, balance);
        accounts.put(accNo, account);
        saveAccounts();
        System.out.println("Account created successfully!");
    }

    private void viewAccount() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine();
        BankAccount account = accounts.get(accNo);
        if(account != null) {
            System.out.println(account);
            System.out.println("Transaction History:");
            for(String t : account.getTransactions()) {
                System.out.println(" - " + t);
            }
        } else {
            System.out.println("Account not found!");
        }
    }

    private void depositMoney() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine();
        BankAccount account = accounts.get(accNo);
        if(account != null) {
            System.out.print("Enter deposit amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            account.deposit(amount);
            saveAccounts();
            System.out.println("Amount deposited successfully!");
        } else {
            System.out.println("Account not found!");
        }
    }

    private void withdrawMoney() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine();
        BankAccount account = accounts.get(accNo);
        if(account != null) {
            System.out.print("Enter withdrawal amount: ");
            double amount = sc.nextDouble();
            sc.nextLine();
            if(account.withdraw(amount)) {
                saveAccounts();
                System.out.println("Withdrawal successful!");
            } else {
                System.out.println("Insufficient balance!");
            }
        } else {
            System.out.println("Account not found!");
        }
    }

    private void deleteAccount() {
        System.out.print("Enter account number: ");
        String accNo = sc.nextLine();
        if(accounts.remove(accNo) != null) {
            saveAccounts();
            System.out.println("Account deleted successfully!");
        } else {
            System.out.println("Account not found!");
        }
    }

    private void transferMoney() {
        System.out.print("Enter sender account number: ");
        String senderAccNo = sc.nextLine();
        System.out.print("Enter receiver account number: ");
        String receiverAccNo = sc.nextLine();

        BankAccount sender = accounts.get(senderAccNo);
        BankAccount receiver = accounts.get(receiverAccNo);

        if(sender == null || receiver == null) {
            System.out.println("Invalid account number(s)!");
            return;
        }

        System.out.print("Enter amount to transfer: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        if(sender.withdraw(amount)) {
            receiver.deposit(amount);
            sender.addTransaction("Transferred " + amount + " to " + receiverAccNo);
            receiver.addTransaction("Received " + amount + " from " + senderAccNo);
            saveAccounts();
            System.out.println("Transfer successful!");
        } else {
            System.out.println("Sender has insufficient balance!");
        }
    }

    private void searchByName() {
        System.out.print("Enter account holder name to search: ");
        String name = sc.nextLine();
        boolean found = false;
        for(BankAccount acc : accounts.values()) {
            if(acc.getAccountHolderName().equalsIgnoreCase(name)) {
                System.out.println(acc);
                found = true;
            }
        }
        if(!found) System.out.println("No accounts found for name: " + name);
    }

    public void menu() {
        while(true) {
            System.out.println("\n=== BANK ACCOUNT MANAGER ===");
            System.out.println("1. Add Account");
            System.out.println("2. View Account & Transactions");
            System.out.println("3. Deposit Money");
            System.out.println("4. Withdraw Money");
            System.out.println("5. Delete Account");
            System.out.println("6. Transfer Money");
            System.out.println("7. Search Account by Name");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch(choice) {
                case 1: addAccount(); break;
                case 2: viewAccount(); break;
                case 3: depositMoney(); break;
                case 4: withdrawMoney(); break;
                case 5: deleteAccount(); break;
                case 6: transferMoney(); break;
                case 7: searchByName(); break;
                case 8: System.out.println("Exiting..."); return;
                default: System.out.println("Invalid choice!");
            }
        }
    }

    public static void main(String[] args) {
        BankManager manager = new BankManager();
        manager.menu();
    }
}
