package com.codurance.training.tasks;

import com.codurance.training.tasks.console.Application;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.Clock;

public final class TaskList {
    private final Application application;

    public static void main(String[] args) {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out), Clock.systemDefaultZone());
    }

    public TaskList(BufferedReader in, PrintWriter out, Clock clock) {
        this.application = new Application(in, out, clock);
    }

    public void run() {
        application.run();
    }
}
