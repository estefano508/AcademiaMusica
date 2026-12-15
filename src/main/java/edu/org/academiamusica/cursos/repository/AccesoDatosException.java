package edu.org.academiamusica.cursos.repository;

/** Indica un error de acceso a la base de datos. */
public class AccesoDatosException extends RuntimeException {

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
