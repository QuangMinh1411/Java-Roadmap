package week8.tuesday;

import java.util.List;

public class PayrollDemo {
    public static void main(String[] args) {
        Employee salaried = new Salaried(1000);
        Employee hourly = new Hourly(20, 15);
        List<Employee> employees = List.of(salaried, hourly);

        int totalPay = 0;
        for (Employee employee : employees) {
            // Override: lúc chạy, kiểu thực tế quyết định bản pay() được gọi.
            int pay = employee.pay();
            totalPay += pay;
            System.out.println(employee.getClass().getSimpleName() + " pay = " + pay);
        }
        System.out.println("Total payroll = " + totalPay);

        // Overload: lúc biên dịch, đối số int chọn pay(int) thay cho pay().
        System.out.println("Hourly pay with a bonus of 50 = " + hourly.pay(50));
    }

    abstract static class Employee {
        abstract int pay();

        int pay(int bonus) {
            return pay() + bonus;
        }
    }

    static final class Salaried extends Employee {
        private final int salary;

        Salaried(int salary) {
            this.salary = salary;
        }

        @Override
        int pay() {
            return salary;
        }
    }

    static final class Hourly extends Employee {
        private final int hours;
        private final int hourlyRate;

        Hourly(int hours, int hourlyRate) {
            this.hours = hours;
            this.hourlyRate = hourlyRate;
        }

        @Override
        int pay() {
            return hours * hourlyRate;
        }
    }
}
