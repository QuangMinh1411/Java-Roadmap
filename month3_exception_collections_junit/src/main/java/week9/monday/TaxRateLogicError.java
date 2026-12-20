package week9.monday;

public class TaxRateLogicError {
    public static void main(String[] args) {
        int amount = 1000;
        int taxRatePercent = 8;
        int tax = amount * taxRatePercent / 100;
        System.out.println(tax);
    }
}
