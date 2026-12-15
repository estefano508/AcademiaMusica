package edu.org.academiamusica.inscripciones;

import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import edu.org.academiamusica.inscripciones.InscripcionService.*;

@Repository
class InscripcionRepository {
    private final JdbcClient db;
    InscripcionRepository(JdbcClient db) { this.db = db; }

    private static final String SELECT = """
        SELECT i.*, c.nombre AS curso_nombre FROM inscripcion i
        JOIN curso c ON c.id=i.curso_id
        """;

    List<Curso> cursos() {
        return db.sql("""
            SELECT c.*, count(i.id)::int AS ocupados FROM curso c
            LEFT JOIN inscripcion i ON i.curso_id=c.id AND i.estado='ACTIVA'
            GROUP BY c.id ORDER BY c.id
            """).query(Curso.class).list();
    }
    List<Salida> listar() {
        return db.sql(SELECT+" ORDER BY i.id DESC").query(Salida.class).list();
    }
    Optional<Salida> buscar(long id) {
        return db.sql(SELECT+" WHERE i.id=?").param(id).query(Salida.class).optional();
    }
    Optional<Salida> porCodigo(String codigo) {
        return db.sql(SELECT+" WHERE i.codigo=?").param(codigo).query(Salida.class).optional();
    }
    Optional<Integer> bloquearCurso(long id) {
        return db.sql("SELECT cupo FROM curso WHERE id=? FOR UPDATE").param(id).query(Integer.class).optional();
    }
    int activas(long curso, long excluir) {
        return db.sql("SELECT count(*) FROM inscripcion WHERE curso_id=? AND estado='ACTIVA' AND id<>?")
            .params(curso, excluir).query(Integer.class).single();
    }
    long crear(Entrada e) {
        return db.sql("""
            INSERT INTO inscripcion(codigo,estudiante_nombre,cedula,fecha_inscripcion,valor,estado,curso_id)
            VALUES (:codigo,:estudianteNombre,:cedula,:fechaInscripcion,:valor,:estado,:cursoId) RETURNING id
            """).paramSource(e).query(Long.class).single();
    }
    int editar(long id, Entrada e) {
        return db.sql("""
            UPDATE inscripcion SET codigo=?, estudiante_nombre=?, cedula=?, fecha_inscripcion=?,
                valor=?, estado=?, curso_id=? WHERE id=?
            """).params(e.codigo(),e.estudianteNombre(),e.cedula(),e.fechaInscripcion(),
                        e.valor(),e.estado(),e.cursoId(),id).update();
    }
    int eliminar(long id) {
        return db.sql("DELETE FROM inscripcion WHERE id=?").param(id).update();
    }
}
