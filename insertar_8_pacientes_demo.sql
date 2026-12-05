-- Registros ficticios para pruebas y demostraciones.
-- No usar estos datos como información de pacientes reales.
SET NAMES utf8mb4;
USE sismed_vida_sana;

INSERT INTO pacientes (
    dni,
    nombres,
    apellidos,
    fecha_nacimiento,
    sexo,
    telefono,
    correo,
    direccion,
    activo,
    fecha_registro
)
SELECT nuevos.dni,
       nuevos.nombres,
       nuevos.apellidos,
       NULL,
       NULL,
       nuevos.telefono,
       nuevos.correo,
       NULL,
       1,
       NOW(6)
FROM (
    SELECT '70000001' AS dni, 'Amelia' AS nombres, 'Rivera Solís' AS apellidos, '910203041' AS telefono, 'amelia.rivera01@example.test' AS correo
    UNION ALL SELECT '40000002', 'Bruno', 'Salazar Paredes', '920304152', 'bruno.salazar02@example.test'
    UNION ALL SELECT '80000003', 'Carla', 'Mendoza Ríos', '930405263', 'carla.mendoza03@example.test'
    UNION ALL SELECT '70000004', 'Daniel', 'Torres Vega', '940506374', 'daniel.torres04@example.test'
    UNION ALL SELECT '40000005', 'Elena', 'Castillo Ruiz', '950607485', 'elena.castillo05@example.test'
    UNION ALL SELECT '80000006', 'Felipe', 'Herrera Soto', '960708596', 'felipe.herrera06@example.test'
    UNION ALL SELECT '70000007', 'Gabriela', 'Navarro León', '970809617', 'gabriela.navarro07@example.test'
    UNION ALL SELECT '40000008', 'Hugo', 'Cárdenas Flores', '980901728', 'hugo.cardenas08@example.test'
) AS nuevos
WHERE NOT EXISTS (
    SELECT 1
    FROM pacientes existente
    WHERE existente.dni = nuevos.dni
);

SELECT COUNT(*) AS pacientes_demo
FROM pacientes paciente
JOIN (
    SELECT '70000001' AS dni, 'Amelia' AS nombres, 'Rivera Solís' AS apellidos
    UNION ALL SELECT '40000002', 'Bruno', 'Salazar Paredes'
    UNION ALL SELECT '80000003', 'Carla', 'Mendoza Ríos'
    UNION ALL SELECT '70000004', 'Daniel', 'Torres Vega'
    UNION ALL SELECT '40000005', 'Elena', 'Castillo Ruiz'
    UNION ALL SELECT '80000006', 'Felipe', 'Herrera Soto'
    UNION ALL SELECT '70000007', 'Gabriela', 'Navarro León'
    UNION ALL SELECT '40000008', 'Hugo', 'Cárdenas Flores'
) AS demo
    ON demo.dni = paciente.dni
   AND demo.nombres = paciente.nombres
   AND demo.apellidos = paciente.apellidos;
