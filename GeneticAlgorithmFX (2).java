package org.example.aiprojectone;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class GeneticAlgorithmFX extends Application {
    static final int PASSCODE_LENGTH = 32;
    static final int POPULATION_SIZE = 100;
    static final int MAX_GENERATIONS = 3000;
    static final int ELITE_COUNT = 2;
    static final int TOURNAMENT_SIZE = 3;

    static final double[] MUTATION_RATES = {0.001, 0.005, 0.01, 0.02, 0.05};

    static Random rand = new Random();
    static int[] TARGET_PASSCODE;

    static class GAResult {
        double mutationRate;
        List<Integer> convergenceData;
        int generationsToSolve;
        long timeMs;
        boolean solved;

        GAResult(double rate, List<Integer> data, int gens, long time, boolean solved) {
            this.mutationRate = rate;
            this.convergenceData = data;
            this.generationsToSolve = gens;
            this.timeMs = time;
            this.solved = solved;
        }
    }

    static int[] generatePasscode() {
        int[] p = new int[PASSCODE_LENGTH];
        for (int i = 0; i < PASSCODE_LENGTH; i++)
            p[i] = rand.nextInt(2);
        return p;
    }

    static int fitness(int[] individual) {
        int score = 0;
        for (int i = 0; i < PASSCODE_LENGTH; i++)
            if (individual[i] == TARGET_PASSCODE[i])
                score++;
        return score;
    }

    static int[] tournamentSelection(List<int[]> population) {
        int bestFitness = -1;
        int[] best = null;

        for (int i = 0; i < TOURNAMENT_SIZE; i++) {
            int[] candidate = population.get(rand.nextInt(population.size()));
            int f = fitness(candidate);
            if (f > bestFitness) {
                bestFitness = f;
                best = candidate;
            }
        }
        return best.clone();
    }

    static int[] crossover(int[] parent1, int[] parent2) {
        int point = rand.nextInt(PASSCODE_LENGTH - 1) + 1;
        int[] child = new int[PASSCODE_LENGTH];

        for (int i = 0; i < PASSCODE_LENGTH; i++)
            child[i] = (i < point) ? parent1[i] : parent2[i];

        return child;
    }

    static void mutate(int[] individual, double mutationRate) {
        for (int i = 0; i < PASSCODE_LENGTH; i++)
            if (rand.nextDouble() < mutationRate)
                individual[i] = 1 - individual[i];
    }

    static GAResult runGA(double mutationRate) {
        long startTime = System.currentTimeMillis();

        List<int[]> population = new ArrayList<>();
        for (int i = 0; i < POPULATION_SIZE; i++)
            population.add(generatePasscode());

        List<Integer> convergenceData = new ArrayList<>();
        int generationsToSolve = MAX_GENERATIONS;
        boolean solved = false;

        for (int generation = 1; generation <= MAX_GENERATIONS; generation++) {
            population.sort((a, b) -> fitness(b) - fitness(a));

            int bestFitness = fitness(population.get(0));
            convergenceData.add(bestFitness);
            if (bestFitness == PASSCODE_LENGTH) {
                generationsToSolve = generation;
                solved = true;
                break;
            }

            List<int[]> newPopulation = new ArrayList<>();

            for (int i = 0; i < ELITE_COUNT; i++)
                newPopulation.add(population.get(i).clone());

            while (newPopulation.size() < POPULATION_SIZE) {
                int[] parent1 = tournamentSelection(population);
                int[] parent2 = tournamentSelection(population);
                int[] child = crossover(parent1, parent2);
                mutate(child, mutationRate);
                newPopulation.add(child);
            }

            population = newPopulation;
        }

        long endTime = System.currentTimeMillis();
        long timeMs = endTime - startTime;

        return new GAResult(mutationRate, convergenceData, generationsToSolve, timeMs, solved);
    }


    static void saveToFile(GAResult result) {
        try {
            String filename = "convergence_rate_" + result.mutationRate + ".csv";
            FileWriter writer = new FileWriter(filename);

            writer.write("Generation,Best_Fitness\n");
            for (int i = 0; i < result.convergenceData.size(); i++) {
                writer.write((i + 1) + "," + result.convergenceData.get(i) + "\n");
            }

            writer.close();
            System.out.println("  Saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    static void printResults(GAResult result) {
        System.out.println("Mutation Rate: " + result.mutationRate);

        if (result.solved) {
            System.out.println("Status:  SOLVED");
            System.out.println("Generations: " + result.generationsToSolve);
            System.out.println("Time taken: " + result.timeMs + " ms (" +
                    String.format("%.2f", result.timeMs / 1000.0) + " seconds)");
        } else {
            System.out.println("Status: ✗ NOT SOLVED");
            System.out.println("Max generations reached: " + MAX_GENERATIONS);
            System.out.println("Best fitness achieved: " +
                    result.convergenceData.get(result.convergenceData.size() - 1) +
                    "/" + PASSCODE_LENGTH);
        }

    }


    static void saveSummaryReport(List<GAResult> results) {
        try {
            FileWriter writer = new FileWriter("summary_report.txt");

            writer.write("    GENETIC ALGORITHM - PASSWORD CRACKER REPORT\n");

            writer.write("Target Passcode: ");
            for (int b : TARGET_PASSCODE) writer.write(String.valueOf(b));
            writer.write("\n\n");

            writer.write("Algorithm Parameters:\n");
            writer.write("  - Passcode Length: " + PASSCODE_LENGTH + " bits\n");
            writer.write("  - Population Size: " + POPULATION_SIZE + "\n");
            writer.write("  - Max Generations: " + MAX_GENERATIONS + "\n");
            writer.write("  - Elite Count: " + ELITE_COUNT + "\n");
            writer.write("  - Tournament Size: " + TOURNAMENT_SIZE + "\n");
            writer.write("\n");

            writer.write("RESULTS FOR EACH MUTATION RATE:\n");

            for (GAResult result : results) {
                writer.write("Mutation Rate: " + result.mutationRate + "\n");
                writer.write("  Status: " + (result.solved ? "SOLVED " : "NOT SOLVED ✗") + "\n");

                if (result.solved) {
                    writer.write("  Generations: " + result.generationsToSolve + "\n");
                    writer.write("  Time: " + result.timeMs + " ms (" +
                            String.format("%.2f", result.timeMs / 1000.0) + " sec)\n");
                } else {
                    writer.write("  Best Fitness: " +
                            result.convergenceData.get(result.convergenceData.size() - 1) +
                            "/" + PASSCODE_LENGTH + "\n");
                }
                writer.write("\n");
            }

            writer.close();

            System.out.println("\n Summary report saved to summary_report.txt");

        } catch (IOException e) {
            System.err.println("Error saving summary: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        TARGET_PASSCODE = generatePasscode();

        System.out.println("    GENETIC ALGORITHM - PASSWORD CRACKER");
        System.out.print("Target Passcode: ");
        for (int b : TARGET_PASSCODE) System.out.print(b);

        List<GAResult> allResults = new ArrayList<>();

        for (double rate : MUTATION_RATES) {
            System.out.println("Running GA with mutation rate = " + rate + "...");
            GAResult result = runGA(rate);
            allResults.add(result);

            printResults(result);
            saveToFile(result);

            showSeparatePlot(result);
        }

        saveSummaryReport(allResults);

        System.out.println("All files and plots generated successfully!");
    }


    private void showSeparatePlot(GAResult result) {
        NumberAxis xAxis = new NumberAxis();
        NumberAxis yAxis = new NumberAxis(0, PASSCODE_LENGTH, 2);

        xAxis.setLabel("Generation");
        yAxis.setLabel("Best Fitness");

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle("Convergence - Mutation Rate = " + result.mutationRate);
        chart.setCreateSymbols(false);

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Best Fitness");

        for (int i = 0; i < result.convergenceData.size(); i++) {
            series.getData().add(new XYChart.Data<>(i + 1, result.convergenceData.get(i)));
        }

        chart.getData().add(series);

        Stage stage = new Stage();
        Scene scene = new Scene(chart, 800, 600);
        stage.setScene(scene);
        stage.setTitle("Mutation Rate = " + result.mutationRate +
                (result.solved ? "  (Solved in " + result.generationsToSolve + " gens)" : " ✗"));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}