package project;

import java.util.Scanner;
import project.controller.GradebookController;
import project.fixture.GradebookFixture;
import project.view.ConsoleGradebookView;

/** Điểm khởi động, lắp ghép Model, View và Controller của một phiên. */
public final class GradebookCli {
    private GradebookCli() {}

    public static void main(String[] args) {
        var book = GradebookFixture.create();
        var view = new ConsoleGradebookView(new Scanner(System.in), System.out);
        new GradebookController(book, view).run();
    }
}
