package org.rdr.radarbox.DSP;

/**
 * FFT (Radix-2 FFT) предоставляет методы для вычисления БПФ
 */
public class FFT {

    public static Complex[] fft(Complex[] x) {
        int n = x.length;

        // базовый случай
        if (n == 1) {
            return new Complex[]{x[0]};
        }

        // проверка что n является степенью двойки
        if (n % 2 != 0) {
            throw new IllegalArgumentException("n is not a power of 2");
        }

        // БПФ четных элементов
        Complex[] even = new Complex[n/2];
        for (int k = 0; k < n/2; k++) {
            even[k] = x[2*k];
        }
        Complex[] q = fft(even);

        // БПФ нечетных элементов
        Complex[] odd = new Complex[n/2];
        for (int k = 0; k < n/2; k++) {
            odd[k] = x[2*k + 1];
        }
        Complex[] r = fft(odd);

        // объединяем
        Complex[] y = new Complex[n];
        for (int k = 0; k < n/2; k++) {
            double kth = -2 * k * Math.PI / n;
            Complex wk = new Complex(Math.cos(kth), Math.sin(kth));
            y[k] = q[k].plus(wk.times(r[k]));
            y[k + n/2] = q[k].minus(wk.times(r[k]));
        }
        return y;
    }

    public static Complex[] ifft(Complex[] x) {
        int n = x.length;
        Complex[] y = new Complex[n];

        // берем сопряженное
        for (int i = 0; i < n; i++) {
            y[i] = x[i].conjugate();
        }

        // вычисляем прямое БПФ
        y = fft(y);

        // берем сопряженное и нормализуем
        for (int i = 0; i < n; i++) {
            y[i] = y[i].conjugate().times(1.0 / n);
        }
        return y;
    }

    public static Complex[] fft(double[] x) {
        Complex[] complexX = new Complex[x.length];
        for (int i = 0; i < x.length; i++) {
            complexX[i] = new Complex(x[i], 0);
        }
        return fft(complexX);
    }

    public static double[] fftMagnitude(double[] x) {
        Complex[] complexResult = fft(x);
        double[] magnitude = new double[complexResult.length];
        for (int i = 0; i < complexResult.length; i++) {
            magnitude[i] = complexResult[i].abs();
        }
        return magnitude;
    }
}