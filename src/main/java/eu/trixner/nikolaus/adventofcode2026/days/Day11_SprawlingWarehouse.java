package eu.trixner.nikolaus.adventofcode2026.days;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.function.ToLongFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Day11_SprawlingWarehouse implements Runnable
{
    private static final String INPUT_FILE_PATH = "src/main/resources/sprawlingWarehouse.txt";

    private static final HashMap<String, Long> REGS = new HashMap<>();
    private static final Pattern REVERSIBLE_ASSIGNMENT = Pattern.compile(
        "acc = (acc|-?\\d+) ([+-]) (acc|-?\\d+)(?: if acc (<=|>=|==|!=|<|>) (-?\\d+))?");

    @Override
    public void run()
    {
        try
        {
            List<String> lines = Files.readAllLines(Path.of(INPUT_FILE_PATH));
            //Part 1
            calc(lines, 2026);
            System.out.println(REGS.get("acc"));

            //Part 2
            System.out.println(countInitialValues(lines, 2026, Long.MIN_VALUE, Long.MAX_VALUE));
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Counts inputs for acc-only translations/reflections with optional constant comparisons.
     * Both bounds are inclusive. Arithmetic must stay within the long range.
     */
    static long countInitialValues(List<String> lines, long target, long minimum, long maximum)
    {
        List<Interval> candidates = List.of(new Interval(target, target));
        //Traverse through the instructions in reverse order, calculating the possible values for acc at each step.
        for (int i = lines.size() - 1; i >= 0; i--)
        {
            Matcher assignment = REVERSIBLE_ASSIGNMENT.matcher(lines.get(i));
            if (!assignment.matches()
                || assignment.group(1).equals("acc") == assignment.group(3).equals("acc"))
            {
                throw new IllegalArgumentException("Unsupported reversible assignment: " + lines.get(i));
            }
            boolean accFirst = assignment.group(1).equals("acc");
            boolean subtract = assignment.group(2).equals("-");
            long constant = Long.parseLong(assignment.group(accFirst ? 3 : 1));
            boolean reflection = subtract && !accFirst;
            long offset = subtract && accFirst ? Math.negateExact(constant) : constant;
            String operator = assignment.group(4);
            long threshold = operator == null ? 0 : Long.parseLong(assignment.group(5));

            List<Interval> predecessors = new ArrayList<>();
            for (Interval interval : candidates)
            {
                Interval inverted = reflection
                    ? new Interval(Math.subtractExact(offset, interval.high()), Math.subtractExact(offset, interval.low()))
                    : new Interval(Math.subtractExact(interval.low(), offset), Math.subtractExact(interval.high(), offset));
                if (operator == null)
                {
                    predecessors.add(inverted);
                }
                else
                {
                    // The condition is evaluated BEFORE the assignment, not on its output.
                    restrict(predecessors, inverted, operator, threshold, true);
                    restrict(predecessors, interval, operator, threshold, false);
                }
            }
            candidates = merge(predecessors);
        }
        long count = 0;
        for (Interval interval : candidates)
        {
            long low = Math.max(minimum, interval.low());
            long high = Math.min(maximum, interval.high());
            if (low <= high)
            {
                count = Math.addExact(count, Math.addExact(Math.subtractExact(high, low), 1));
            }
        }
        return count;
    }

    private static void restrict(List<Interval> result, Interval interval, String operator, long threshold, boolean truth)
    {
        if (!truth)
        {
            operator = switch (operator)
            {
                case "<" -> ">=";
                case "<=" -> ">";
                case ">" -> "<=";
                case ">=" -> "<";
                case "==" -> "!=";
                case "!=" -> "==";
                default -> throw new IllegalArgumentException("Unknown comparison: " + operator);
            };
        }
        switch (operator)
        {
            case "<" ->
            {
                if (threshold != Long.MIN_VALUE)
                {
                    intersect(result, interval, Long.MIN_VALUE, threshold - 1);
                }
            }
            case "<=" -> intersect(result, interval, Long.MIN_VALUE, threshold);
            case ">" ->
            {
                if (threshold != Long.MAX_VALUE)
                {
                    intersect(result, interval, threshold + 1, Long.MAX_VALUE);
                }
            }
            case ">=" -> intersect(result, interval, threshold, Long.MAX_VALUE);
            case "==" -> intersect(result, interval, threshold, threshold);
            case "!=" ->
            {
                restrict(result, interval, "<", threshold, true);
                restrict(result, interval, ">", threshold, true);
            }
            default -> throw new IllegalArgumentException("Unknown comparison: " + operator);
        }
    }

    private static void intersect(List<Interval> result, Interval interval, long low, long high)
    {
        low = Math.max(low, interval.low());
        high = Math.min(high, interval.high());
        if (low <= high)
        {
            result.add(new Interval(low, high));
        }
    }

    private static List<Interval> merge(List<Interval> intervals)
    {
        intervals.sort(Comparator.comparingLong(Interval::low));
        List<Interval> merged = new ArrayList<>();
        for (Interval interval : intervals)
        {
            if (!merged.isEmpty())
            {
                Interval previous = merged.getLast();
                if (interval.low() <= previous.high()
                    || (previous.high() != Long.MAX_VALUE && interval.low() == previous.high() + 1))
                {
                    merged.set(merged.size() - 1, new Interval(previous.low(), Math.max(previous.high(), interval.high())));
                    continue;
                }
            }
            merged.add(interval);
        }
        return merged;
    }

    private record Interval(long low, long high)
    {
    }

    private void calc(List<String> lines, long initialAcc)
    {
        REGS.put("acc", initialAcc);
        for (String line : lines)
        {
            String[] assignment = line.split(" = ");
            String target = assignment[0];
            String expression = assignment[1];
            if (expression.contains("if"))
            {
                String[] parts = expression.split(" if ");
                String valuePart = parts[0];
                String conditionPart = parts[1];

                if (evaluateCondition(conditionPart))
                {
                    REGS.put(target, calculate(valuePart));
                }
            }
            else
            {
                REGS.put(target, calculate(expression));
            }
        }

    }

    private boolean evaluateCondition(String conditionPart)
    {
        if (conditionPart.contains(" < "))
        {
            String[] parts = conditionPart.split(" < ");
            return getValue().applyAsLong(parts[0]) < getValue().applyAsLong(parts[1]);
        }
        else if (conditionPart.contains(" > "))
        {
            String[] parts = conditionPart.split(" > ");
            return getValue().applyAsLong(parts[0]) > getValue().applyAsLong(parts[1]);
        }
        else if (conditionPart.contains("<="))
        {
            String[] parts = conditionPart.split(" <= ");
            return getValue().applyAsLong(parts[0]) <= getValue().applyAsLong(parts[1]);
        }
        else if (conditionPart.contains(">="))
        {
            String[] parts = conditionPart.split(" >= ");
            return getValue().applyAsLong(parts[0]) >= getValue().applyAsLong(parts[1]);
        }
        else if (conditionPart.contains("=="))
        {
            String[] parts = conditionPart.split(" == ");
            return getValue().applyAsLong(parts[0]) == getValue().applyAsLong(parts[1]);
        }
        else if (conditionPart.contains("!="))
        {
            String[] parts = conditionPart.split(" != ");
            return getValue().applyAsLong(parts[0]) != getValue().applyAsLong(parts[1]);
        }
        return false;
    }

    private long calculate(String valuePart)
    {
        if (valuePart.contains("+"))
        {
            String[] parts = valuePart.split(" \\+ ");
            return getValue().applyAsLong(parts[0]) + getValue().applyAsLong(parts[1]);
        }
        else if (valuePart.contains("-"))
        {
            String[] parts = valuePart.split(" - ");
            return getValue().applyAsLong(parts[0]) - getValue().applyAsLong(parts[1]);
        }
        else
        {
            return getValue().applyAsLong(valuePart);
        }
    }

    public ToLongFunction<String> getValue()
    {
        return (String s) ->
        {
            if (REGS.containsKey(s))
            {
                return REGS.get(s);
            }
            else if (s.matches("-?\\d+"))
            {
                return Long.parseLong(s);
            }
            else
            {
                return 0;
            }
        };
    }
}
