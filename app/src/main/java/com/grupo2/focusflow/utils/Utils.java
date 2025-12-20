package com.grupo2.focusflow.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class Utils {
    public static String centerString(String texto, int len) {
        if (texto == null || texto.length() >= len) {
            return texto;
        }
        int pad = (len - texto.length()) / 2;
        return String.format("%" + pad + "s%s%" + (len - pad - texto.length()) + "s", "", texto, "");
    }

    public static String centerString(String texto) {
        if (texto == null || texto.length() >= 30) {
            return texto;
        }
        int pad = (30 - texto.length()) / 2;
        return String.format("%" + pad + "s%s%" + (30 - pad - texto.length()) + "s", "", texto, "");
    }

    public static String centerString(int num) {
        String texto = Integer.toString(num);
        return centerString(texto);
    }

    public static String centerString(LocalDate date) {
        if (date == null)
            return centerString("");
        String texto = date.toString();
        return centerString(texto);
    }

    public static LocalDate stringToLocalDate(String date) {
        String patron = "dd/MM/yyyy";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(patron);
        LocalDate fecha = null;



        try {

            // El paso CLAVE: Parsear (convertir) el String a LocalDate
            // Le pasamos el texto del usuario y el "manual" (formatter)
            fecha = LocalDate.parse(date, formatter);
            return fecha;

        } catch (DateTimeParseException e) {
            //  Manejar el error si el usuario escribió mal la fecha
            return fecha;
        }

    }

    public static boolean isInt( String num) {
        try {
            Integer.parseInt(num);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean inInterval(String text, int max) {
        return inInterval(text, 1, max);
    }

    public static boolean inInterval(String text,int min, int max) {
        if (isInt(text)) {
            int num =  Integer.valueOf(text);
            boolean respuesta = ((num >= min) && ( num <= max));
            return respuesta;
        }
        return false;
    }

    public static int max(ArrayList<Integer> lista) {
        int maximo = 0;
        for (int num: lista) {
            if (num > maximo) {
                maximo = num;
            }
        }
        return maximo;
    }
}
