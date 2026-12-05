package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.junit.Assert.assertEquals;

public final class ApplicationTest {

    @Test
    public void showsEmptyListWhenNothingWasAdded() {
        assertEquals(output(), run("show"));
    }

    @Test
    public void showsProjectsWithTheirTasks() {
        assertEquals(
                output(
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        "",
                        "training",
                        "    [ ] 3: Four Elements of Simple Design",
                        ""),
                run(
                        "add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "add project training",
                        "add task training Four Elements of Simple Design",
                        "show"));
    }

    @Test
    public void checksAndUnchecksTasks() {
        assertEquals(
                output(
                        "secrets",
                        "    [x] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        "",
                        "secrets",
                        "    [ ] 1: Eat more donuts.",
                        "    [ ] 2: Destroy all humans.",
                        ""),
                run(
                        "add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "check 1",
                        "show",
                        "uncheck 1",
                        "show"));
    }

    @Test
    public void reportsUnknownProject() {
        assertEquals(
                output("Could not find a project with the name \"nope\"."),
                run("add task nope Something"));
    }

    @Test
    public void reportsUnknownTaskWhenChecking() {
        assertEquals(
                output("Could not find a task with an ID of 7."),
                run("check 7"));
    }

    @Test
    public void reportsUnknownCommand() {
        assertEquals(
                output("I don't know what the command \"dance\" is."),
                run("dance"));
    }

    @Test
    public void printsHelp() {
        assertEquals(
                output(
                        "Commands:",
                        "  show",
                        "  add project <project name>",
                        "  add task <project name> <task description>",
                        "  check <task ID>",
                        "  uncheck <task ID>",
                        "  deadline <task ID> <yyyy-MM-dd>",
                        ""),
                run("help"));
    }

    @Test
    public void assignsADeadlineToAnExistingTask() {
        assertEquals(
                output(
                        "secrets",
                        "    [ ] 1: Eat more donuts. (deadline: 2026-12-24)",
                        ""),
                run(
                        "add project secrets",
                        "add task secrets Eat more donuts.",
                        "deadline 1 2026-12-24",
                        "show"));
    }

    @Test
    public void reportsUnknownTaskWhenAssigningADeadline() {
        assertEquals(
                output("Could not find a task with an ID of 3."),
                run("deadline 3 2026-12-24"));
    }

    @Test
    public void rejectsMalformedDeadlines() {
        assertEquals(
                output("Invalid date \"tomorrow\". Use the format yyyy-MM-dd."),
                run("add project p", "add task p x", "deadline 1 tomorrow"));
    }

    private static String run(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String command : commands) {
            input.append(command).append(lineSeparator());
        }
        input.append("quit").append(lineSeparator());
        StringWriter written = new StringWriter();
        Clock clock = Clock.fixed(Instant.parse("2026-12-05T10:00:00Z"), ZoneOffset.UTC);
        new TaskList(new BufferedReader(new StringReader(input.toString())), new PrintWriter(written), clock).run();
        return written.toString().replaceAll("(?m)^(> )+", "");
    }

    private static String output(String... lines) {
        StringBuilder expected = new StringBuilder();
        for (String line : lines) {
            expected.append(line).append(lineSeparator());
        }
        return expected.toString();
    }
}
