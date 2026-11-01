import java.io.*;   //всё для работы с файлами; * значит «все классы пакета» (File, FileWriter, PrintWriter, IOException и другие)
import java.util.ArrayList; //динамический массив
import java.util.Random;
import java.util.Scanner;

//модуль со вспомогательными функциями для работы с массивом действительных чисел
//основной тип данных - обычный массив double[]
//ArrayList используется только там, где он действительно удобен: при чтении файла,
// в котором заранее неизвестно, сколько чисел (размер обычного массива менять нельзя)
//
// ВАЖНО: функции этого модуля НЕ ловят исключения сами, а бросают их (throw / throws)
// Функция не знает, как сообщить об ошибке пользователю (экран, файл, окно...),
// это знает только тот код, который её вызвал - там исключения и обрабатываются
public class ArrayUtils {

    /**
     * Создаёт массив из n случайных чисел в диапазоне [min, max)
     *
     * @param n   количество элементов (0 допустимо - получится пустой массив)
     * @param min нижняя граница диапазона
     * @param max верхняя граница диапазона
     * @return новый массив double[] длиной n
     * @throws IllegalArgumentException если n < 0 или min > max
     */
    public static double[] fillRandom(int n, double min, double max) {
        if (n < 0) {
            throw new IllegalArgumentException("Количество элементов не может быть отрицательным");
        }
        if (min > max) {
            throw new IllegalArgumentException("Минимум диапазона не может быть больше максимума");
        }

        double[] array = new double[n];   //обычный массив: размер задаётся один раз при создании
        Random random = new Random();

        for (int i = 0; i < array.length; i++) {   //array.length - длина массива (свойство, без скобок)
            //random.nextDouble() даёт число [0; 1), растягиваем на длину диапазона и сдвигаем на min
            array[i] = min + random.nextDouble() * (max - min);
        }
        return array;
    }

    /**
     * Выводит массив на экран по 10 элементов в строке
     *
     * @param array массив для вывода
     * @throws IllegalArgumentException если array == null
     */
    public static void printArray(double[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Массив не задан.");
        }
        for (int i = 0; i < array.length; i++) {
            System.out.printf("%8.3f ", array[i]);   //array[i] - элемент обычного массива по индексу
            if ((i + 1) % 10 == 0) {                 //после каждого 10-го элемента - новая строка
                System.out.println();
            }
        }
        if (array.length % 10 != 0) {                //закрываем неполную последнюю строку
            System.out.println();
        }
    }

    /**
     * Вычисляет сумму модулей элементов: |a1| + |a2| + ... + |an|
     * Исключения здесь не обрабатываются (нет try/catch): функция только считает,
     * а как сообщить об ошибке - решает вызывающий код
     *
     * @param array массив чисел (может быть пустым - тогда сумма равна 0)
     * @return сумма модулей
     * @throws IllegalArgumentException если array == null
     */
    public static double sumOfAbs(double[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Массив не задан.");
        }
        double sum = 0;
        for (double value : array) {   //for-each: по очереди берём каждый элемент массива
            sum += Math.abs(value);
        }
        return sum;
    }

    //текстовые файлы

    /**
     * Сохраняет массив в текстовый файл: одно число на строке
     * файл создаётся, а если уже есть - перезаписывается
     *
     * @param array    массив для сохранения
     * @param filename путь к файлу
     * @throws IllegalArgumentException если array == null
     * @throws IOException              если файл нельзя создать или записать
     *                                  (нет прав, неверный путь, диск заполнен)
     */
    public static void saveToFile(double[] array, String filename) throws IOException {
        if (array == null) {
            throw new IllegalArgumentException("Массив не задан.");
        }
        //try-with-resources: writer закроется автоматически в конце блока, даже при ошибке
        //new FileWriter(...) бросает IOException, если файл нельзя создать/открыть
        try (PrintWriter writer = new PrintWriter(filename)) {
            for (double value : array) {
                writer.println(value);   //каждое число - в отдельную строку файла
            }
        }
    }

    /**
     * Читает массив из текстового файла (одно число на строке)
     * Количество чисел в файле произвольное и заранее неизвестно, поэтому
     * числа сначала собираются в ArrayList (он растёт сам), а в конце
     * переносятся в обычный массив double[]
     *
     * @param filename путь к файлу
     * @return массив прочитанных чисел (пустой, если в файле нет чисел)
     * @throws IOException если файл не найден, не читается, или в нём
     *                     есть строка, которая не является числом
     */
    public static double[] fillFromFile(String filename) throws IOException {
        ArrayList<Double> list = new ArrayList<>();   //здесь ArrayList удобен: размер заранее неизвестен

        //new Scanner(new File(...)) бросает FileNotFoundException, если файла нет
        //(это подтип IOException, поэтому подходит под throws IOException)
        try (Scanner sc = new Scanner(new File(filename))) {
            //Scanner сам пропускает пробелы, табуляции и пустые строки между числами,
            //поэтому trim(), continue и break не нужны

            while (sc.hasNext()) {
                String f = sc.next();
                try {
                    list.add(Double.parseDouble(f));
                } catch (NumberFormatException e) {
                    //не число: функция не знает, как сообщить об этом пользователю,
                    //поэтому превращает ошибку в IOException и бросает выше
                    throw new IOException("Файл содержит некорректные данные: \"" + f + "\"", e);
                }
            }
        }
        return listToArray(list);
    }
    //Лишние массивы использовать нежелательно: они занимают дополнительную память и требуют лишнего копирования

    //вспомогательный метод: переносит данные из ArrayList<Double> в обычный массив double[]
    private static double[] listToArray(ArrayList<Double> list) {
        double[] array = new double[list.size()];   //теперь размер известен - создаём обычный массив
        for (int i = 0; i < array.length; i++) {
            array[i] = list.get(i);                  //Double -> double (автоматическая распаковка)
        }
        return array;
    }

    //бинарные файлы

    /**
     * Сохраняет массив в бинарный файл: сначала количество элементов (int, 4 байта)
     * затем сами числа (double, по 8 байт каждое)
     *
     * @param array    массив для сохранения
     * @param filename путь к файлу
     * @throws IllegalArgumentException если array == null
     * @throws IOException              если файл нельзя создать или записать
     */
    public static void saveToFileBinary(double[] array, String filename) throws IOException {
        if (array == null) {
            throw new IllegalArgumentException("Массив не задан.");
        }
        try (DataOutputStream out =
                     new DataOutputStream(new BufferedOutputStream(new FileOutputStream(filename)))) {
            out.writeInt(array.length);   //сначала записываем, сколько чисел будет дальше
            for (double value : array) {
                out.writeDouble(value);
            }
        }
    }

    /**
     * Читает массив из бинарного файла, созданного методом saveToFileBinary
     *
     * @param filename путь к файлу
     * @return прочитанный массив
     * @throws IOException если файл не найден, повреждён (отрицательное количество
     *                     элементов) или закончился раньше времени (EOFException)
     */
    public static double[] fillFromFileBinary(String filename) throws IOException {
        try (DataInputStream in =
                     new DataInputStream(new BufferedInputStream(new FileInputStream(filename)))) {
            int n = in.readInt();   //сначала читаем количество чисел
            if (n < 0) {
                throw new IOException("Повреждённый файл: отрицательное количество элементов (" + n + ")");
            }
            double[] array = new double[n];   //размер известен из файла - ArrayList не нужен
            for (int i = 0; i < n; i++) {
                array[i] = in.readDouble();
            }
            return array;
        }
    }
}