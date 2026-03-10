import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    long time;

    Transaction(int id, int amount, String merchant, String account, long time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

public class TransactionAnalyzer {

    List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public void findTwoSum(int target) {

        HashMap<Integer, Transaction> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                System.out.println("Pair: (" + other.id + ", " + t.id + ")");
            }

            map.put(t.amount, t);
        }
    }

    public void findTwoSumWithinHour(int target) {

        HashMap<Integer, Transaction> map = new HashMap<>();

        for (Transaction t : transactions) {

            int complement = target - t.amount;

            if (map.containsKey(complement)) {

                Transaction other = map.get(complement);

                if (Math.abs(t.time - other.time) <= 3600000) {
                    System.out.println("Pair within 1 hour: (" + other.id + ", " + t.id + ")");
                }
            }

            map.put(t.amount, t);
        }
    }

    public void detectDuplicates() {

        HashMap<String, List<Transaction>> map = new HashMap<>();

        for (Transaction t : transactions) {

            String key = t.amount + "-" + t.merchant;

            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t);
        }

        for (String key : map.keySet()) {

            List<Transaction> list = map.get(key);

            if (list.size() > 1) {

                System.out.print("Duplicate: ");

                for (Transaction t : list) {
                    System.out.print("id:" + t.id + " ");
                }

                System.out.println();
            }
        }
    }

    public void findKSum(int k, int target) {
        kSumHelper(0, k, target, new ArrayList<>());
    }

    private void kSumHelper(int start, int k, int target, List<Transaction> path) {

        if (k == 0 && target == 0) {

            System.out.print("K-Sum: ");

            for (Transaction t : path) {
                System.out.print(t.id + " ");
            }

            System.out.println();
            return;
        }

        if (k == 0) return;

        for (int i = start; i < transactions.size(); i++) {

            Transaction t = transactions.get(i);

            path.add(t);
            kSumHelper(i + 1, k - 1, target - t.amount, path);
            path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {

        TransactionAnalyzer analyzer = new TransactionAnalyzer();

        analyzer.addTransaction(new Transaction(1, 500, "StoreA", "acc1", System.currentTimeMillis()));
        analyzer.addTransaction(new Transaction(2, 300, "StoreB", "acc2", System.currentTimeMillis()));
        analyzer.addTransaction(new Transaction(3, 200, "StoreC", "acc3", System.currentTimeMillis()));

        analyzer.findTwoSum(500);
        analyzer.findTwoSumWithinHour(500);
        analyzer.detectDuplicates();
        analyzer.findKSum(3, 1000);
    }
}