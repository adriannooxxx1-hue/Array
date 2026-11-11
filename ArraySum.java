import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;

//Автор: Луговик Е.С.
//Задание: даны натуральное число n и действительные числа a1,...,an.
//Вычислить |a1| + ... + |an|
//
//Здесь в main мы знаем как сообщить пользователю об ошибке (вывести текст в консоль),
//поэтому все исключения от функций ArrayUtils ловятся именно здесь, в месте вызова
//Программа не прерывается посреди main через return: любая ветка доходит до конца main
public class ArraySum {

    /**
     * - блок catch перехватывает исключение и позволяет его обработать
     *   (вывести понятное сообщение), после чего программа продолжает работу;
     * - если метод может бросить исключение, а оно не перехвачено ни в одном catch,
     *   выполнение прерывается и программа аварийно завершается.
     * поэтому все вызовы методов, которые могут бросить исключение
     * (чтение и запись файлов, разбор аргументов, ввод), обёрнуты в try/catch прямо здесь
     */

    public static void main(String[] args) {

        double[] array = null;   //основной массив (обычный). null означает "данные не получены"

        if (args.length == 1 && (args[0].equals("help") || args[0].equals("--help"))) {
            //подсказка
            printHelp();

        } else if (args.length == 1) {
            //режим: один аргумент - имя файла, из которого загружаем массив
            try {
                array = ArrayUtils.fillFromFile(args[0]);
            } catch (IOException e) {
                //IOException: файл не найден / не читается / в файле не число
                System.out.println("Ошибка чтения файла \"" + args[0] + "\": " + e.getMessage());
            }

        } else if (args.length == 3) {
            //режим: аргументы n min max
            try {
                int n = Integer.parseInt(args[0]);
                double min = Double.parseDouble(args[1]);
                double max = Double.parseDouble(args[2]);
                array = ArrayUtils.fillRandom(n, min, max);
            } catch (NumberFormatException e) {
                //NumberFormatException: один из аргументов не является числом
                //Этот catch должен стоять перед IllegalArgumentException, потому что
                //NumberFormatException - его подтип (иначе код не скомпилируется)
                System.out.println("Ошибка: аргументы должны быть числами. Пример: java ArraySum 20 -50 50");
            } catch (IllegalArgumentException e) {
                //IllegalArgumentException: n < 0 или min > max (бросает fillRandom)
                System.out.println("Ошибка: " + e.getMessage());
            }

        } else if (args.length == 0) {
            //режим: аргументов нет - спрашиваем n через Scanner
            Scanner scanner = new Scanner(System.in);
            try {
                System.out.print("Введите количество элементов n: ");
                int n = scanner.nextInt();
                if (n > 0) {
                    array = ArrayUtils.fillRandom(n, -50, 50);
                } else {
                    System.out.println("Ошибка: n должно быть натуральным числом (больше нуля).");
                }
            } catch (InputMismatchException e) {
                //InputMismatchException: введено не целое число
                System.out.println("Ошибка: n должно быть целым числом.");
            }
            scanner.close();

        } else {
            System.out.println("Неверное количество аргументов.");
            printHelp();
        }

        //дальше работаем, только если массив получен
        if (array != null) {
            System.out.println("Массив:");
            ArrayUtils.printArray(array);

            try {
                double result = ArrayUtils.sumOfAbs(array);
                System.out.printf("Сумма модулей элементов: %.6f%n", result);
            } catch (IllegalArgumentException e) {
                //IllegalArgumentException: массив равен null (бросает sumOfAbs)
                System.out.println("Ошибка вычисления: " + e.getMessage());
            }

            //сохранение в файлы: текстовый и бинарный
            try {
                ArrayUtils.saveToFile(array, "array_output.txt");
                System.out.println("Массив сохранён в текстовый файл array_output.txt");
            } catch (IOException e) {
                //IOException: файл нельзя создать или записать
                System.out.println("Ошибка сохранения в текстовый файл: " + e.getMessage());
            }

            try {
                ArrayUtils.saveToFileBinary(array, "array_output.bin");
                System.out.println("Массив сохранён в бинарный файл array_output.bin");
            } catch (IOException e) {
                System.out.println("Ошибка сохранения в бинарный файл: " + e.getMessage());
            }
        }
    }

    private static void printHelp() {
        System.out.println("Использование:");
        System.out.println("  java ArraySum                      - ввод n через консоль, случайная генерация");
        System.out.println("  java ArraySum n min max            - сгенерировать n чисел в диапазоне [min, max)");
        System.out.println("  java ArraySum имя_файла.txt        - загрузить массив из текстового файла");
        System.out.println("  java ArraySum help | --help        - показать эту подсказку");
        System.out.println("Пример: java ArraySum 20 -50 50");
    }
}