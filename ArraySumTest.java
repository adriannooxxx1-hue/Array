import java.io.File;
import java.io.IOException;
import java.util.Arrays;

//Тесты функций ArrayUtils. Запускать с флагом -ea, иначе assert игнорируется:
//java -ea ArraySumTest
//main объявлен с throws IOException: тесту не нужна обработка ошибок,
//если что-то сломается - пусть программа упадёт и покажет причину
public class ArraySumTest {
    public static void main(String[] args) throws IOException {

        //ТЕСТ 1: обычный случай. |1.5| + |-2.5| + |3.0| = 7.0 (посчитано вручную)
        double[] array1 = {1.5, -2.5, 3.0};
        double result1 = ArrayUtils.sumOfAbs(array1);
        assert Math.abs(result1 - 7.0) < 1e-9   //допуск вместо ==: у дробных чисел бывает погрешность
                : "Тест 1 провален: ожидалось 7.0, получено " + result1;

        //ТЕСТ 2: крайний случай - пустой массив, сумма ровно 0
        double[] array2 = new double[0];
        assert ArrayUtils.sumOfAbs(array2) == 0.0
                : "Тест 2 провален: сумма пустого массива должна быть 0";

        //ТЕСТ 3: крайний случай - все элементы отрицательные. 1 + 2 + 3 + 4 = 10
        double[] array3 = {-1.0, -2.0, -3.0, -4.0};
        double result3 = ArrayUtils.sumOfAbs(array3);
        assert Math.abs(result3 - 10.0) < 1e-9
                : "Тест 3 провален: ожидалось 10.0, получено " + result3;

        //файлы

        double[] original = {1.1, -2.2, 3.3, -4.4};

        //ТЕСТ 4: записали в текстовый файл и прочитали обратно - должно получиться то же самое
        ArrayUtils.saveToFile(original, "test_array.txt");
        double[] loaded = ArrayUtils.fillFromFile("test_array.txt");
        assert Arrays.equals(original, loaded)   //Arrays.equals сравнивает массивы по элементам
                : "Тест 4 провален: получено " + Arrays.toString(loaded);
        new File("test_array.txt").delete();     //убираем временный файл

        //ТЕСТ 5: крайний случай - несуществующий файл должен давать IOException
        boolean thrown = false;                  //флажок: было ли исключение
        try {
            ArrayUtils.fillFromFile("файл_которого_точно_нет.txt");
        } catch (IOException e) {
            thrown = true;
        }
        assert thrown : "Тест 5 провален: несуществующий файл должен давать IOException";

        //ТЕСТ 6: то же самое для бинарного файла
        ArrayUtils.saveToFileBinary(original, "test_array.bin");
        double[] loadedBin = ArrayUtils.fillFromFileBinary("test_array.bin");
        assert Arrays.equals(original, loadedBin)
                : "Тест 6 провален: получено " + Arrays.toString(loadedBin);
        new File("test_array.bin").delete();

        //если дошли досюда - ни один assert не сработал
        System.out.println("Все тесты пройдены успешно.");
    }
}