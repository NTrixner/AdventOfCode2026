package eu.trixner.nikolaus.adventofcode2026.days;

import eu.trixner.nikolaus.adventofcode2026.utils.LinearEquationSolver;
import eu.trixner.nikolaus.adventofcode2026.utils.LinearEquationSolver.PointEquation;
import eu.trixner.nikolaus.adventofcode2026.utils.LinearEquationSolver.Equation;
import eu.trixner.nikolaus.adventofcode2026.utils.Point;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

public class Day7_LavaFlows implements Runnable {

    public static final String INPUT_FILE_PATH = "src/main/resources/lavaFlows.txt";

    @Override
    public void run() {
        try {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            HashMap<String, List<String>> statements = getStatements(lines);
            HashMap<String, Point> resolvedPoints = new HashMap<>();
            statements.forEach((key, defs) -> defs.stream()
                    .filter(def -> def.startsWith("at"))
                    .findFirst()
                    .ifPresent(def -> resolvedPoints.put(key, getAt(def))));

            System.out.println(resolveCoordinates("SHOVEL", statements, resolvedPoints));
            System.out.println(resolveCoordinates("X", statements, resolvedPoints));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Point resolveCoordinates(
            String key,
            HashMap<String, List<String>> statements,
            HashMap<String, Point> resolvedPoints
    ) {
        solveWithLinearSystem(statements, resolvedPoints);
        Point resolved = resolvedPoints.get(key);
        if (resolved == null) {
            throw new IllegalStateException("Could not resolve " + key);
        }
        return resolved;
    }

    private HashMap<String, List<String>> getStatements(List<String> lines) {
        return lines.stream()
                .map(line -> line.split("is", 2))
                .collect(
                        HashMap::new,
                        (map, parts) -> map.computeIfAbsent(parts[0].trim(), k -> new ArrayList<>()).add(parts[1].trim()),
                        HashMap::putAll
                );
    }

    private Point getAt(String atStatement) {
        String[] coords = atStatement.substring(2).split(",");
        return new Point(Integer.parseInt(coords[0].trim()), Integer.parseInt(coords[1].trim()));
    }

    private void solveWithLinearSystem(HashMap<String, List<String>> statements, HashMap<String, Point> resolvedPoints) {
        Function<HashMap<String, List<String>>, List<String>> collectVariableNames = source -> {
            Set<String> names = new HashSet<>();

            for (Map.Entry<String, List<String>> entry : source.entrySet()) {
                names.add(entry.getKey());
                for (String statement : entry.getValue()) {
                    if (statement.startsWith("at")) {
                        continue;
                    }
                    if (statement.contains("from")) {
                        names.add(statement.split("from")[1].trim());
                    } else if (statement.startsWith("between")) {
                        String[] parts = statement.substring(7).split("and");
                        names.add(parts[0].trim());
                        names.add(parts[1].trim());
                    }
                }
            }

            return names.stream().sorted().toList();
        };

        List<String> variableNames = collectVariableNames.apply(statements);
        Map<String, Integer> indexByName = new HashMap<>();
        for (int i = 0; i < variableNames.size(); i++) {
            indexByName.put(variableNames.get(i), i);
        }

        BiFunction<HashMap<String, List<String>>, Map<String, Integer>, List<PointEquation>> buildLinearEquations =
                (source, indices) -> {
                    List<PointEquation> equations = new ArrayList<>();

                    for (Map.Entry<String, List<String>> entry : source.entrySet()) {
                        String definedKey = entry.getKey();
                        int definedIndex = indices.get(definedKey);

                        for (String statement : entry.getValue()) {
                            if (statement.startsWith("at")) {
                                Point point = getAt(statement);
                                equations.add(new PointEquation(
                                        new int[] {definedIndex},
                                        new double[] {1d},
                                        point
                                ));
                                continue;
                            }

                            if (statement.contains("from")) {
                                String[] parts = statement.split("from");
                                String[] offsets = parts[0].trim().split(",");
                                int dx = Integer.parseInt(offsets[0].trim());
                                int dy = Integer.parseInt(offsets[1].trim());
                                int otherIndex = indices.get(parts[1].trim());

                                equations.add(new PointEquation(
                                        new int[] {definedIndex, otherIndex},
                                        new double[] {1d, -1d},
                                        new Point(dx, dy)
                                ));
                                continue;
                            }

                            if (statement.startsWith("between")) {
                                String[] parts = statement.substring(7).split("and");
                                int firstIndex = indices.get(parts[0].trim());
                                int secondIndex = indices.get(parts[1].trim());

                                equations.add(new PointEquation(
                                        new int[] {definedIndex, firstIndex, secondIndex},
                                        new double[] {2d, -1d, -1d},
                                        new Point(0, 0)
                                ));
                                continue;
                            }

                            throw new IllegalStateException("Unknown statement for " + definedKey + ": " + statement);
                        }
                    }
                    return equations;
                };

        List<PointEquation> equations = buildLinearEquations.apply(statements, indexByName);
        List<Equation> xEquations = equations.stream()
                .map(eq -> new Equation(eq.indices(), eq.coefficients(), eq.rhs().x()))
                .toList();
        List<Equation> yEquations = equations.stream()
                .map(eq -> new Equation(eq.indices(), eq.coefficients(), eq.rhs().y()))
                .toList();

        double[] xSolution = LinearEquationSolver.solve(variableNames.size(), xEquations);
        double[] ySolution = LinearEquationSolver.solve(variableNames.size(), yEquations);

        for (int i = 0; i < variableNames.size(); i++) {
            int x = (int) Math.round(xSolution[i]);
            int y = (int) Math.round(ySolution[i]);
            resolvedPoints.put(variableNames.get(i), new Point(x, y));
        }
    }

}
