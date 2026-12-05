package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.ErrorRecord;
import com.codurance.training.tasks.domain.Report;
import com.codurance.training.tasks.domain.ReportGroup;
import com.codurance.training.tasks.domain.TaskRecord;
import java.io.PrintWriter;

final class ReportPrinter {
    private final PrintWriter out;

    ReportPrinter(PrintWriter out) {
        this.out = out;
    }

    void print(Report report) {
        for (ReportGroup group : report.groups()) {
            out.println(group.title());
            for (TaskRecord task : group.tasks()) {
                out.printf("    [%c] %s: %s%s%n", task.done() ? 'x' : ' ', task.id(), task.description(), deadlineSuffix(task));
            }
            out.println();
        }
    }

    private static String deadlineSuffix(TaskRecord task) {
        return task.deadline().isEmpty() ? "" : " (deadline: " + task.deadline() + ")";
    }

    void print(ErrorRecord error) {
        switch (error.kind()) {
            case UNKNOWN_PROJECT:
                out.printf("Could not find a project with the name \"%s\".%n", error.offendingValue());
                break;
            case INVALID_DATE:
                out.printf("Invalid date \"%s\". Use the format yyyy-MM-dd.%n", error.offendingValue());
                break;
            case INVALID_ID:
                out.printf("Invalid ID \"%s\". Only letters and digits are allowed.%n", error.offendingValue());
                break;
            case DUPLICATE_ID:
                out.printf("A task with the ID \"%s\" already exists.%n", error.offendingValue());
                break;
            case UNKNOWN_TASK:
                out.printf("Could not find a task with an ID of %s.%n", error.offendingValue());
                break;
        }
    }

    void printHelp() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [--id <task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  delete <task ID>");
        out.println("  today");
        out.println("  deadline <task ID> <yyyy-MM-dd>");
        out.println();
    }

    void printUnknownView(String view) {
        out.printf("I don't know what the view \"%s\" is. Use: view by project|date|deadline.%n", view);
    }

    void printUnknownCommand(String command) {
        out.printf("I don't know what the command \"%s\" is.%n", command);
    }
}
