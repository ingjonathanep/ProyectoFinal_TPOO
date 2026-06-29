package modelo;

import java.util.UUID;

public class GeneradorToken {

    public static String generarToken() {

        return UUID.randomUUID()
                .toString()
                .substring(0,8)
                .toUpperCase();
    }
}