package com.codurance.training.tasks.console;

import com.codurance.training.tasks.domain.ByDateView;
import com.codurance.training.tasks.domain.ByDeadlineView;
import com.codurance.training.tasks.domain.ByProjectView;
import com.codurance.training.tasks.domain.Day;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DomainError;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.Projects;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskView;
import com.codurance.training.tasks.domain.TodayView;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Application {
    private static final String QUIT = "quit";
    private static final String ID_OPTION = "--id";

    private interface Command {
        void execute(String arguments);
    }

    private final Projects projects;
    private final Map<String, TaskView> views = new LinkedHashMap<>();
    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final BufferedReader in;
    private final PrintWriter out;
    private final ReportPrinter printer;

    public Application(BufferedReader in, PrintWriter out, Clock clock) {
        this.projects = new Projects(clock);
        this.in = in;
        this.out = out;
        this.printer = new ReportPrinter(out);
        views.put("project", new ByProjectView());
        views.put("date", new ByDateView());
        views.put("deadline", new ByDeadlineView());
        commands.put("view", this::view);
        commands.put("add", this::add);
        commands.put("check", arguments -> projects.check(new TaskId(arguments)));
        commands.put("uncheck", arguments -> projects.uncheck(new TaskId(arguments)));
        commands.put("delete", arguments -> projects.delete(new TaskId(arguments)));
        commands.put("today", arguments -> printer.print(projects.view(new TodayView(clock))));
        commands.put("deadline", this::deadline);
        commands.put("help", arguments -> printer.printHelp());
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String line = readLine();
            if (line == null || line.equals(QUIT)) {
                break;
            }
            execute(line);
        }
        out.flush();
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void execute(String line) {
        String[] parts = split(line, 2);
        Command command = commands.get(parts[0]);
        if (command == null) {
            printer.printUnknownCommand(parts[0]);
            return;
        }
        try {
            command.execute(parts[1]);
        } catch (DomainError error) {
            printer.print(error.toRecord());
        }
    }

    private void add(String arguments) {
        String[] parts = split(arguments, 2);
        if (parts[0].equals("project")) {
            projects.addProject(new ProjectName(parts[1]));
        } else if (parts[0].equals("task")) {
            String[] projectTask = split(parts[1], 2);
            addTask(new ProjectName(projectTask[0]), projectTask[1]);
        }
    }

    private void addTask(ProjectName project, String descriptionOrCustomId) {
        if (descriptionOrCustomId.startsWith(ID_OPTION + " ")) {
            String[] idDescription = split(descriptionOrCustomId.substring(ID_OPTION.length() + 1), 2);
            projects.addTask(project, new TaskId(idDescription[0]), new Description(idDescription[1]));
        } else {
            projects.addTask(project, new Description(descriptionOrCustomId));
        }
    }

    private void view(String arguments) {
        String[] parts = split(arguments, 2);
        TaskView view = parts[0].equals("by") ? views.get(parts[1]) : null;
        if (view == null) {
            printer.printUnknownView(arguments);
            return;
        }
        printer.print(projects.view(view));
    }

    private void deadline(String arguments) {
        String[] parts = split(arguments, 2);
        projects.deadline(new TaskId(parts[0]), new Day(parts[1]));
    }

    private static String[] split(String text, int count) {
        String[] raw = text.split(" ", count);
        String[] parts = new String[count];
        for (int i = 0; i < count; i++) {
            parts[i] = i < raw.length ? raw[i] : "";
        }
        return parts;
    }
}
