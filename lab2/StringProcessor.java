package org.example;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Formatter;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class StringProcessor {

    public static List<String> tokenize(String text, String delimiters) {
        List<String> tokens = new ArrayList<>();
        StringTokenizer tokenizer = new StringTokenizer(text, delimiters);
        while (tokenizer.hasMoreTokens()) {
            tokens.add(tokenizer.nextToken());
        }
        return tokens;
    }

    public static Double[] extractDoubles(List<String> tokens) {
        List<Double> doublesList = new ArrayList<>();
        for (String token : tokens) {
            if (isValidDouble(token)) {
                doublesList.add(Double.parseDouble(token));
            }
        }
        return doublesList.toArray(new Double[0]);
    }

    private static boolean isValidDouble(String token) {
        if (!token.contains(".") && !token.contains("e") && !token.contains("E")) {
            return false;
        }
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static Date[] extractAndSortDates(List<String> tokens) {
        List<Date> validDates = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd:MM:yy");
        sdf.setLenient(false);

        try {
            Pattern datePattern = Pattern.compile("^\\d{2}:\\d{2}:\\d{2}$");
            for (String token : tokens) {
                if (isValidDouble(token)) {
                    continue;
                }
                Matcher matcher = datePattern.matcher(token);
                if (matcher.matches()) {
                    try {
                        Date date = sdf.parse(token);
                        validDates.add(date);
                    } catch (ParseException ignored) {
                    }
                }
            }
        } catch (PatternSyntaxException e) {
            System.err.println("Ошибка в регулярном выражении даты: " + e.getMessage());
        }

        Date[] dateArray = validDates.toArray(new Date[0]);
        Arrays.sort(dateArray, new Comparator<Date>() {
            @Override
            public int compare(Date d1, Date d2) {
                return d1.compareTo(d2);
            }
        });
        return dateArray;
    }

    public static String insertRandomBeforeFirstDouble(String original, List<String> tokens, Double[] doubles) {
        Random random = new Random();
        int randNum = random.nextInt(900) + 100;
        String randomStr = "[" + randNum + "]";

        StringBuilder sb = new StringBuilder(original);

        if (doubles.length > 0) {
            String firstDoubleToken = null;
            for (String token : tokens) {
                if (isValidDouble(token)) {
                    firstDoubleToken = token;
                    break;
                }
            }
            if (firstDoubleToken != null) {
                int pos = sb.indexOf(firstDoubleToken);
                if (pos != -1) {
                    sb.insert(pos, randomStr + " ");
                    return sb.toString();
                }
            }
        }

        sb.insert(sb.length(), " " + randomStr);
        return sb.toString();
    }

    public static String removeShortestDigitToCyrillicSubstring(String text) {
        try {
            Pattern pattern = Pattern.compile("[0-9].*?[а-яА-ЯёЁ]");
            Matcher matcher = pattern.matcher(text);

            String shortest = null;
            int minStart = -1;
            int minEnd = -1;

            for (int i = 0; i < text.length(); i++) {
                if (Character.isDigit(text.charAt(i))) {
                    matcher.region(i, text.length());
                    if (matcher.lookingAt()) {
                        String candidate = matcher.group();
                        if (shortest == null || candidate.length() < shortest.length()) {
                            shortest = candidate;
                            minStart = matcher.start();
                            minEnd = matcher.end();
                        }
                    }
                }
            }

            if (shortest != null) {
                StringBuilder sb = new StringBuilder(text);
                sb.delete(minStart, minEnd);
                return sb.toString();
            }
        } catch (PatternSyntaxException e) {
            System.err.println("Ошибка регулярного выражения: " + e.getMessage());
        }
        return text;
    }

    public static String demonstrateStringAndBuilderMethods(String text, String delimiters) {
        StringBuilder report = new StringBuilder();

        if (!text.isEmpty()) {
            char firstChar = text.charAt(0);
            int firstSpace = text.indexOf(' ');
            int lastSpace = text.lastIndexOf(' ');

            int copyLen = Math.min(5, text.length());
            char[] buffer = new char[copyLen];
            text.getChars(0, copyLen, buffer, 0);

            String sub = text.substring(0, copyLen);
            String replaced = text.replace(delimiters.charAt(0), '_');
            String[] splitPreview = text.split("[" + Pattern.quote(delimiters) + "]+");

            StringBuilder demoSb = new StringBuilder(sub);
            demoSb.reverse();

            report.append(String.format("Первый символ: '%c', indexOf(' ')=%d, lastIndexOf(' ')=%d\n",
                    firstChar, firstSpace, lastSpace));
            report.append("getChars (первые 5 символов): ").append(new String(buffer)).append("\n");
            report.append("substring + reverse: ").append(demoSb).append("\n");
            report.append("replace первого разделителя на '_': ").append(replaced).append("\n");
            report.append("Количество частей через String.split: ").append(splitPreview.length).append("\n");
        }
        return report.toString();
    }

    public static String formatLocaleNumbersAndDates(Double[] doubles, Date[] sortedDates) {
        Locale locale = new Locale("ru", "BY");
        NumberFormat currencyFmt = NumberFormat.getCurrencyInstance(locale);
        NumberFormat percentFmt = NumberFormat.getPercentInstance(locale);
        DecimalFormat decimalFmt = new DecimalFormat("#,##0.00");
        DateFormat dateFmt = DateFormat.getDateInstance(DateFormat.MEDIUM, locale);

        Formatter fmt = new Formatter(locale);
        fmt.format("=== Форматирование с учетом Locale (%s) ===\n", locale.toString());

        if (doubles.length > 0) {
            double val = doubles[0];
            fmt.format("Первое вещественное число: %s\n", decimalFmt.format(val));
            fmt.format("Как денежная единица:      %s\n", currencyFmt.format(val));
            fmt.format("Как проценты:              %s\n", percentFmt.format(val / 100.0));
        } else {
            fmt.format("Вещественные числа не найдены.\n");
        }

        fmt.format("Отсортированные даты (%d шт.): ", sortedDates.length);
        for (Date d : sortedDates) {
            fmt.format("[%s] ", dateFmt.format(d));
        }
        fmt.format("\n");

        String result = fmt.toString();
        fmt.close();
        return result;
    }
}
