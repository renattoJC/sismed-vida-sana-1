-- Registros ficticios para pruebas y demostraciones.
-- No usar estos datos como información de profesionales reales.
SET NAMES utf8mb4;
USE sismed_vida_sana;

UPDATE medicos
SET telefono = CASE dni
        WHEN '99999901' THEN '912345670'
        WHEN '99999902' THEN '923456781'
        WHEN '99999903' THEN '934567892'
        WHEN '99999904' THEN '945678903'
        WHEN '99999905' THEN '956789014'
        WHEN '99999906' THEN '967890125'
        WHEN '99999907' THEN '978901236'
        WHEN '99999908' THEN '989012347'
        WHEN '00000001' THEN '912345670'
        WHEN '00000002' THEN '923456781'
        WHEN '00000003' THEN '934567892'
        WHEN '00000004' THEN '945678903'
        WHEN '00000005' THEN '956789014'
        WHEN '00000006' THEN '967890125'
        WHEN '00000007' THEN '978901236'
        WHEN '00000008' THEN '989012347'
    END,
    cmp = CASE dni
        WHEN '99999901' THEN '710001'
        WHEN '99999902' THEN '420002'
        WHEN '99999903' THEN '830003'
        WHEN '99999904' THEN '740004'
        WHEN '99999905' THEN '450005'
        WHEN '99999906' THEN '860006'
        WHEN '99999907' THEN '770007'
        WHEN '99999908' THEN '480008'
        WHEN '00000001' THEN '710001'
        WHEN '00000002' THEN '420002'
        WHEN '00000003' THEN '830003'
        WHEN '00000004' THEN '740004'
        WHEN '00000005' THEN '450005'
        WHEN '00000006' THEN '860006'
        WHEN '00000007' THEN '770007'
        WHEN '00000008' THEN '480008'
    END,
    dni = CASE dni
        WHEN '99999901' THEN '71234567'
        WHEN '99999902' THEN '42345678'
        WHEN '99999903' THEN '83456789'
        WHEN '99999904' THEN '74567890'
        WHEN '99999905' THEN '45678901'
        WHEN '99999906' THEN '86789012'
        WHEN '99999907' THEN '77890123'
        WHEN '99999908' THEN '48901234'
        WHEN '00000001' THEN '71234567'
        WHEN '00000002' THEN '42345678'
        WHEN '00000003' THEN '83456789'
        WHEN '00000004' THEN '74567890'
        WHEN '00000005' THEN '45678901'
        WHEN '00000006' THEN '86789012'
        WHEN '00000007' THEN '77890123'
        WHEN '00000008' THEN '48901234'
    END
WHERE (dni = '99999901' AND nombres = 'Médico Demo 01' AND apellidos = 'Prueba')
   OR (dni = '99999902' AND nombres = 'Médico Demo 02' AND apellidos = 'Prueba')
   OR (dni = '99999903' AND nombres = 'Médico Demo 03' AND apellidos = 'Prueba')
   OR (dni = '99999904' AND nombres = 'Médico Demo 04' AND apellidos = 'Prueba')
   OR (dni = '99999905' AND nombres = 'Médico Demo 05' AND apellidos = 'Prueba')
   OR (dni = '99999906' AND nombres = 'Médico Demo 06' AND apellidos = 'Prueba')
   OR (dni = '99999907' AND nombres = 'Médico Demo 07' AND apellidos = 'Prueba')
   OR (dni = '99999908' AND nombres = 'Médico Demo 08' AND apellidos = 'Prueba')
   OR (dni = '00000001' AND nombres = 'Médico Demo 01' AND apellidos = 'Prueba')
   OR (dni = '00000002' AND nombres = 'Médico Demo 02' AND apellidos = 'Prueba')
   OR (dni = '00000003' AND nombres = 'Médico Demo 03' AND apellidos = 'Prueba')
   OR (dni = '00000004' AND nombres = 'Médico Demo 04' AND apellidos = 'Prueba')
   OR (dni = '00000005' AND nombres = 'Médico Demo 05' AND apellidos = 'Prueba')
   OR (dni = '00000006' AND nombres = 'Médico Demo 06' AND apellidos = 'Prueba')
   OR (dni = '00000007' AND nombres = 'Médico Demo 07' AND apellidos = 'Prueba')
   OR (dni = '00000008' AND nombres = 'Médico Demo 08' AND apellidos = 'Prueba');

UPDATE medicos
SET nombres = CASE dni
        WHEN '71234567' THEN 'Ana Lucía'
        WHEN '42345678' THEN 'Mateo'
        WHEN '83456789' THEN 'Camila'
        WHEN '74567890' THEN 'Diego'
        WHEN '45678901' THEN 'Valeria'
        WHEN '86789012' THEN 'Santiago'
        WHEN '77890123' THEN 'Daniela'
        WHEN '48901234' THEN 'Nicolás'
    END,
    apellidos = CASE dni
        WHEN '71234567' THEN 'Rojas Paredes'
        WHEN '42345678' THEN 'Salazar Vega'
        WHEN '83456789' THEN 'Torres Cárdenas'
        WHEN '74567890' THEN 'Valdivia Soto'
        WHEN '45678901' THEN 'Mendoza Ruiz'
        WHEN '86789012' THEN 'Herrera León'
        WHEN '77890123' THEN 'Castillo Ríos'
        WHEN '48901234' THEN 'Paredes Flores'
    END
WHERE (dni = '71234567' AND nombres = 'Médico Demo 01' AND apellidos = 'Prueba')
   OR (dni = '42345678' AND nombres = 'Médico Demo 02' AND apellidos = 'Prueba')
   OR (dni = '83456789' AND nombres = 'Médico Demo 03' AND apellidos = 'Prueba')
   OR (dni = '74567890' AND nombres = 'Médico Demo 04' AND apellidos = 'Prueba')
   OR (dni = '45678901' AND nombres = 'Médico Demo 05' AND apellidos = 'Prueba')
   OR (dni = '86789012' AND nombres = 'Médico Demo 06' AND apellidos = 'Prueba')
   OR (dni = '77890123' AND nombres = 'Médico Demo 07' AND apellidos = 'Prueba')
   OR (dni = '48901234' AND nombres = 'Médico Demo 08' AND apellidos = 'Prueba');

INSERT INTO medicos (
    dni,
    nombres,
    apellidos,
    especialidad,
    telefono,
    correo,
    cmp,
    activo,
    fecha_registro
)
SELECT nuevos.dni,
       nuevos.nombres,
       nuevos.apellidos,
       nuevos.especialidad,
       nuevos.telefono,
       NULL,
       nuevos.cmp,
       1,
       NOW(6)
FROM (
    SELECT '71234567' AS dni, 'Ana Lucía' AS nombres, 'Rojas Paredes' AS apellidos, 'Dermatología' AS especialidad, '912345670' AS telefono, '710001' AS cmp
    UNION ALL SELECT '42345678', 'Mateo', 'Salazar Vega', 'Pediatría', '923456781', '420002'
    UNION ALL SELECT '83456789', 'Camila', 'Torres Cárdenas', 'Neurología', '934567892', '830003'
    UNION ALL SELECT '74567890', 'Diego', 'Valdivia Soto', 'Ginecología', '945678903', '740004'
    UNION ALL SELECT '45678901', 'Valeria', 'Mendoza Ruiz', 'Oftalmología', '956789014', '450005'
    UNION ALL SELECT '86789012', 'Santiago', 'Herrera León', 'Traumatología', '967890125', '860006'
    UNION ALL SELECT '77890123', 'Daniela', 'Castillo Ríos', 'Endocrinología', '978901236', '770007'
    UNION ALL SELECT '48901234', 'Nicolás', 'Paredes Flores', 'Medicina Interna', '989012347', '480008'
) AS nuevos
WHERE NOT EXISTS (
    SELECT 1
    FROM medicos existente
    WHERE existente.dni = nuevos.dni
);
