BEGIN;
CREATE TABLE curso (
 id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 nombre VARCHAR(80) NOT NULL UNIQUE,
 cupo INTEGER NOT NULL CHECK (cupo BETWEEN 1 AND 40)
);
CREATE TABLE inscripcion (
 id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 codigo VARCHAR(8) NOT NULL UNIQUE CHECK (codigo ~ '^INS-[0-9]{4}$'),
 estudiante_nombre VARCHAR(100) NOT NULL CHECK (length(trim(estudiante_nombre)) >= 2),
 cedula VARCHAR(10) NOT NULL CHECK (cedula ~ '^[0-9]{10}$'),
 fecha_inscripcion DATE NOT NULL,
 valor NUMERIC(10,2) NOT NULL CHECK (valor >= 0),
 estado VARCHAR(8) NOT NULL CHECK (estado IN ('ACTIVA','RETIRADA')),
 curso_id BIGINT NOT NULL REFERENCES curso(id)
);
INSERT INTO curso(nombre,cupo) VALUES
 ('Piano individual',1),('Guitarra acústica',10),('Canto',8),('Violín',6),('Batería',4);
INSERT INTO inscripcion(codigo,estudiante_nombre,cedula,fecha_inscripcion,valor,estado,curso_id) VALUES
 ('INS-0001','Ana Vega','0100000001','2026-10-01',90,'ACTIVA',1),
 ('INS-0002','Luis Paz','0100000002','2026-10-04',75,'ACTIVA',2),
 ('INS-0003','Elena Mora','0100000003','2026-10-06',0,'RETIRADA',3),
 ('INS-0004','José Luna','0100000004','2026-10-08',85,'ACTIVA',4),
 ('INS-0005','Sara Ortiz','0100000005','2026-10-12',80,'ACTIVA',5);
COMMIT;
