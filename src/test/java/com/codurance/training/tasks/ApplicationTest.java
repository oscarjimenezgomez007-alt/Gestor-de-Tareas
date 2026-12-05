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
                        "  add task <project name> [--id <task ID>] <task description>",
                        "  check <task ID>",
                        "  uncheck <task ID>",
                        "  delete <task ID>",
                        "  today",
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

    @Test
    public void todayListsOnlyPendingTasksDueToday() {
        assertEquals(
                output(
                        "secrets",
                        "    [ ] 1: Due today. (deadline: 2026-12-05)",
                        "",
                        "training",
                        "    [ ] 5: Also today. (deadline: 2026-12-05)",
                        ""),
                run(
                        "add project secrets",
                        "add task secrets Due today.",
                        "add task secrets Due tomorrow.",
                        "add task secrets Done today.",
                        "add task secrets No deadline.",
                        "add project training",
                        "add task training Also today.",
                        "deadline 1 2026-12-05",
                        "deadline 2 2026-12-06",
                        "deadline 3 2026-12-05",
                        "check 3",
                        "deadline 5 2026-12-05",
                        "today"));
    }

    @Test
    public void todayShowsNothingWhenNoTaskIsDue() {
        assertEquals(output(), run("add project p", "add task p x", "today"));
    }

    @Test
    public void tasksCanHaveCustomAlphanumericIds() {
        assertEquals(
                output(
                        "secrets",
                        "    [x] donut1: Eat more donuts.",
                        "    [ ] 1: Destroy all humans.",
                        ""),
                run(
                        "add project secrets",
                        "add task secrets --id donut1 Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "check donut1",
                        "show"));
    }

    @Test
    public void generatedIdsSkipCustomIdsAlreadyInUse() {
        assertEquals(
                output(
                        "p",
                        "    [ ] 1: custom",
                        "    [ ] 2: generated",
                        ""),
                run("add project p", "add task p --id 1 custom", "add task p generated", "show"));
    }

    @Test
    public void rejectsIdsWithSpecialCharacters() {
        assertEquals(
                output("Invalid ID \"bad-id\". Only letters and digits are allowed."),
                run("add project p", "add task p --id bad-id something"));
    }

    @Test
    public void rejectsDuplicatedIds() {
        assertEquals(
                output("A task with the ID \"a1\" already exists."),
                run("add project p", "add task p --id a1 one", "add task p --id a1 two"));
    }

    @Test
    public void deletesATaskPermanently() {
        assertEquals(
                output(
                        "secrets",
                        "    [ ] 2: Destroy all humans.",
                        "",
                        "Could not find a task with an ID of 1."),
                run(
                        "add project secrets",
                        "add task secrets Eat more donuts.",
                        "add task secrets Destroy all humans.",
                        "delete 1",
                        "show",
                        "check 1"));
    }

    @Test
    public void reportsUnknownTaskWhenDeleting() {
        assertEquals(
                output("Could not find a task with an ID of 4."),
                run("delete 4"));
    }

    @Test
    public void deletedCustomIdsCanBeReused() {
        assertEquals(
                output("p", "    [ ] a: again", ""),
                run("add project p", "add task p --id a first", "delete a", "add task p --id a again", "show"));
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
