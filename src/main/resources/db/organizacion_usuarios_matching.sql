-- =============================================================================
-- BackIt - Organizacion coherente de usuarios y matching
-- Aplicar: psql -h 127.0.0.1 -p 5433 -U postgres -d BackIt -f organizacion_usuarios_matching.sql
--
-- Se conservan las reclamaciones y la entrega ya registradas (coincidencias 3 y 4).
-- Se ajustan solo los pares sin reclamacion (coincidencias 1 y 2).
-- =============================================================================

-- ---------------------------------------------------------------------------
-- 1) Usuarios coherentes con su rol (IDs intactos)
-- ---------------------------------------------------------------------------
UPDATE usuario SET nombre='Paul Sebastian', apellido='Aguas Llumiquinga',
    correo='psaguasl@uce.edu.ec', actualizado_en=now() WHERE id=1;
UPDATE usuario SET nombre='Andy Kenn', apellido='Suquilandi Sislema',
    correo='aksuquilandi@uce.edu.ec', actualizado_en=now() WHERE id=2;
UPDATE usuario SET nombre='Maria Fernanda', apellido='Rodriguez',
    correo='mrodriguez@uce.edu.ec', actualizado_en=now() WHERE id=3;
UPDATE usuario SET nombre='Joseph', apellido='Condor Palacios',
    correo='jcondor@uce.edu.ec', actualizado_en=now() WHERE id=4;
UPDATE usuario SET nombre='Ana Lucia', apellido='Sislema Vega',
    correo='asislema@uce.edu.ec', actualizado_en=now() WHERE id=5;

SELECT setval(pg_get_serial_sequence('usuario','id'), (SELECT max(id) FROM usuario));

-- Altas solo si no existen (el script se puede repetir sin duplicar)
INSERT INTO usuario (institucion_id, rol_id, nombre, apellido, correo, password_hash,
                     estado, creado_en, actualizado_en)
SELECT 1, 5, 'Carlos Andres', 'Paredes', 'cparedes@uce.edu.ec', password_hash,
       'ACTIVO', now(), now() FROM usuario WHERE id=3
  AND NOT EXISTS (SELECT 1 FROM usuario WHERE correo='cparedes@uce.edu.ec');

INSERT INTO usuario (institucion_id, rol_id, nombre, apellido, correo, password_hash,
                     estado, creado_en, actualizado_en)
SELECT 1, 4, 'Lucia Elena', 'Vargas', 'lvargas@uce.edu.ec', password_hash,
       'ACTIVO', now(), now() FROM usuario WHERE id=3
  AND NOT EXISTS (SELECT 1 FROM usuario WHERE correo='lvargas@uce.edu.ec');

INSERT INTO usuario (institucion_id, rol_id, nombre, apellido, correo, password_hash,
                     estado, creado_en, actualizado_en)
SELECT NULL, 2, 'Roberto', 'Diaz Mendoza', 'rdiaz@uce.edu.ec', password_hash,
       'ACTIVO', now(), now() FROM usuario WHERE id=3
  AND NOT EXISTS (SELECT 1 FROM usuario WHERE correo='rdiaz@uce.edu.ec');

-- ---------------------------------------------------------------------------
-- 2) Restaurar los pares YA reclamados (coincidencias 3 y 4)
--    Así su reclamacion, evidencia, entrega y auditoria siguen siendo coherentes.
-- ---------------------------------------------------------------------------
UPDATE reporte_perdida SET
    descripcion='audifonos sony whithe 1000xm4 negros con estuche de Viaje',
    caracteristicas_privadas='numero de serie 3C284019 espuma izquierda desgastada',
    categoria_id=1, ubicacion_perdida_id=2,
    fecha_perdida=TIMESTAMPTZ '2026-12-19 10:50:00-05',
    estado='COINCIDENCIA', actualizado_en=now()
WHERE id=5;

UPDATE reporte_perdida SET
    descripcion='calculadora casio fx 570 es negra con funda y pilas nuevas',
    caracteristicas_privadas='grabado aula 302 clave de profesor',
    categoria_id=4, ubicacion_perdida_id=2,
    fecha_perdida=TIMESTAMPTZ '2026-12-20 07:40:00-05',
    estado='COINCIDENCIA', actualizado_en=now()
WHERE id=6;

-- ---------------------------------------------------------------------------
-- 3) Pares SIN reclamacion: dejan de coincidir (no todo es 100%)
--    Se quitan sus sugerencias y se dejan como reportes ACTIVOS sin match.
-- ---------------------------------------------------------------------------
DELETE FROM coincidencia WHERE id IN (1,2)
    AND NOT EXISTS (SELECT 1 FROM reclamacion r WHERE r.coincidencia_id = coincidencia.id);
DELETE FROM notificacion WHERE tipo='MATCH';

UPDATE reporte_perdida SET
    descripcion='llavero de metal con dos llaves',
    caracteristicas_privadas='sin marcas especiales',
    categoria_id=5, ubicacion_perdida_id=1,
    fecha_perdida=TIMESTAMPTZ '2026-12-13 08:00:00-05',
    estado='ACTIVO', actualizado_en=now()
WHERE id=3;

UPDATE reporte_perdida SET
    descripcion='guantes de lana grises',
    caracteristicas_privadas='talla unica',
    categoria_id=3, ubicacion_perdida_id=1,
    fecha_perdida=TIMESTAMPTZ '2026-12-12 16:00:00-05',
    estado='ACTIVO', actualizado_en=now()
WHERE id=4;

-- ---------------------------------------------------------------------------
-- 4) Verificacion
-- ---------------------------------------------------------------------------
SELECT u.id, u.nombre, u.apellido, u.correo, r.nombre AS rol, u.institucion_id
FROM usuario u JOIN rol r ON r.id=u.rol_id ORDER BY u.id;

SELECT id,objeto_encontrado_id,reporte_perdida_id,estado,puntaje_total
FROM coincidencia ORDER BY id;

SELECT id,titulo,categoria_id,estado FROM reporte_perdida ORDER BY id;
