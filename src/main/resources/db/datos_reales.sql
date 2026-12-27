-- =============================================================================
-- BackIt - Datos de demostración REALISTAS (objetos perdidos + hallazgos)
-- Reproducir en la BD BackIt:
--   psql -h 127.0.0.1 -p 5433 -U postgres -d BackIt -f datos_reales.sql
--
-- Cada par (hallazgo + reporte) tiene la MISMA categoría, ubicación, fecha,
-- descripción y señas, por lo que el motor de coincidencias dará ~100 puntos.
--
-- Los registros de ejemplo anteriores (ids 1 y 2) NO se borran automáticamente.
-- Si quieres quitarlos, ejecuta manualmente el bloque comentado al final.
-- =============================================================================

-- Usuarios existentes: 3 = USUARIO_FINAL (dueño de los reportes),
--                      4 = PERSONAL_CUSTODIA (registra los hallazgos).
-- Institución 1. Categorías: 1 Electrónica, 2 Documentos, 3 Prendas,
--                            4 Accesorios, 5 Otros.
-- Ubicaciones: 1 FICA (SEDE), 2 Quimica (EDIFICIO).

-- ---------------------------------------------------------------------------
-- PAR 1: Laptop Lenovo ThinkPad
-- ---------------------------------------------------------------------------
INSERT INTO objeto_encontrado
    (institucion_id, titulo, descripcion, caracteristicas_privadas, categoria_id,
     ubicacion_id, encontrado_por_id, fecha_encontrado, estado, codigo_qr, creado_en)
VALUES
    (1, 'Laptop Lenovo ThinkPad T480',
     'laptop negra lenovo thinkpad t480 con cargador y mochila',
     'serie PF2X1RGB memoria 16gb ssd 512gb teclado español',
     1, 1, 4, TIMESTAMPTZ '2026-12-18 10:30:00-05', 'REGISTRADO',
     gen_random_uuid(), now());

INSERT INTO reporte_perdida
    (institucion_id, usuario_id, titulo, descripcion, caracteristicas_privadas,
     categoria_id, ubicacion_perdida_id, fecha_perdida, estado, creado_en, actualizado_en)
VALUES
    (1, 3, 'Laptop Lenovo ThinkPad T480',
     'laptop negra lenovo thinkpad t480 con cargador y mochila',
     'serie PF2X1RGB memoria 16gb ssd 512gb teclado español',
     1, 1, TIMESTAMPTZ '2026-12-18 09:15:00-05', 'ACTIVO', now(), now());

-- ---------------------------------------------------------------------------
-- PAR 2: Billetera de cuero
-- ---------------------------------------------------------------------------
INSERT INTO objeto_encontrado
    (institucion_id, titulo, descripcion, caracteristicas_privadas, categoria_id,
     ubicacion_id, encontrado_por_id, fecha_encontrado, estado, codigo_qr, creado_en)
VALUES
    (1, 'Billetera de cuero marron',
     'billetera de cuero marron con tarjetas y documento de identidad',
     'costura roja iniciales JAP cierre dorado',
     4, 1, 4, TIMESTAMPTZ '2026-12-17 16:00:00-05', 'REGISTRADO',
     gen_random_uuid(), now());

INSERT INTO reporte_perdida
    (institucion_id, usuario_id, titulo, descripcion, caracteristicas_privadas,
     categoria_id, ubicacion_perdida_id, fecha_perdida, estado, creado_en, actualizado_en)
VALUES
    (1, 3, 'Billetera de cuero marron',
     'billetera de cuero marron con tarjetas y documento de identidad',
     'costura roja iniciales JAP cierre dorado',
     4, 1, TIMESTAMPTZ '2026-12-17 15:20:00-05', 'ACTIVO', now(), now());

-- ---------------------------------------------------------------------------
-- PAR 3: Audífonos Sony
-- ---------------------------------------------------------------------------
INSERT INTO objeto_encontrado
    (institucion_id, titulo, descripcion, caracteristicas_privadas, categoria_id,
     ubicacion_id, encontrado_por_id, fecha_encontrado, estado, codigo_qr, creado_en)
VALUES
    (1, 'Audifonos Sony WH-1000XM4',
     'audifonos sony whithe 1000xm4 negros con estuche de Viaje',
     'numero de serie 3C284019 espuma izquierda desgastada',
     1, 2, 4, TIMESTAMPTZ '2026-12-19 11:45:00-05', 'REGISTRADO',
     gen_random_uuid(), now());

INSERT INTO reporte_perdida
    (institucion_id, usuario_id, titulo, descripcion, caracteristicas_privadas,
     categoria_id, ubicacion_perdida_id, fecha_perdida, estado, creado_en, actualizado_en)
VALUES
    (1, 3, 'Audifonos Sony WH-1000XM4',
     'audifonos sony whithe 1000xm4 negros con estuche de Viaje',
     'numero de serie 3C284019 espuma izquierda desgastada',
     1, 2, TIMESTAMPTZ '2026-12-19 10:50:00-05', 'ACTIVO', now(), now());

-- ---------------------------------------------------------------------------
-- PAR 4: Calculadora Casio
-- ---------------------------------------------------------------------------
INSERT INTO objeto_encontrado
    (institucion_id, titulo, descripcion, caracteristicas_privadas, categoria_id,
     ubicacion_id, encontrado_por_id, fecha_encontrado, estado, codigo_qr, creado_en)
VALUES
    (1, 'Calculadora Casio fx-570ES',
     'calculadora casio fx 570 es negra con funda y pilas nuevas',
     'grabado aula 302 clave de profesor',
     4, 2, 4, TIMESTAMPTZ '2026-12-20 08:10:00-05', 'REGISTRADO',
     gen_random_uuid(), now());

INSERT INTO reporte_perdida
    (institucion_id, usuario_id, titulo, descripcion, caracteristicas_privadas,
     categoria_id, ubicacion_perdida_id, fecha_perdida, estado, creado_en, actualizado_en)
VALUES
    (1, 3, 'Calculadora Casio fx-570ES',
     'calculadora casio fx 570 es negra con funda y pilas nuevas',
     'grabado aula 302 clave de profesor',
     4, 2, TIMESTAMPTZ '2026-12-20 07:40:00-05', 'ACTIVO', now(), now());

-- ---------------------------------------------------------------------------
-- OPCIONAL: quitar los registros de ejemplo (asasas / kjdksdskdjsj / Xiaomi)
-- Solo si ya no los necesitas. Respeta el orden por claves foráneas.
-- ---------------------------------------------------------------------------
-- DELETE FROM evidencia_devolucion WHERE reclamacion_id IN
--     (SELECT id FROM reclamacion WHERE coincidencia_id IN
--      (SELECT id FROM coincidencia WHERE objeto_encontrado_id IN (1,2)));
-- DELETE FROM reclamacion WHERE coincidencia_id IN
--     (SELECT id FROM coincidencia WHERE objeto_encontrado_id IN (1,2));
-- DELETE FROM coincidencia WHERE objeto_encontrado_id IN (1,2)
--     OR reporte_perdida_id IN (1,2);
-- DELETE FROM notificacion WHERE titulo LIKE '%objeto%';
-- DELETE FROM reporte_perdida WHERE id IN (1,2);
-- DELETE FROM objeto_encontrado WHERE id IN (1,2);
