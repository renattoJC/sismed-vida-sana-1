-- Citas y paciente ficticios para pruebas y demostraciones.
-- No usar estos datos como información clínica real.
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
SELECT '00000000',
       'Paciente Demo',
       'Prueba',
       NULL,
       NULL,
       NULL,
       NULL,
       NULL,
       1,
       NOW(6)
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1
    FROM pacientes
    WHERE dni = '00000000'
);

INSERT INTO citas (
    paciente_id,
    medico_id,
    fecha_hora,
    fecha_registro,
    motivo,
    estado
)
SELECT paciente.id,
       medico.id,
       demo.fecha_hora,
       NOW(6),
       demo.motivo,
       demo.estado
FROM (
    SELECT '71234567' AS medico_dni,
           DATE_SUB(NOW(6), INTERVAL 1 DAY) AS fecha_hora,
           '[DEMO] Cita atendida - ejemplo 01' AS motivo,
           'ATENDIDA' AS estado
    UNION ALL
    SELECT '42345678',
           DATE_ADD(NOW(6), INTERVAL 1 DAY),
           '[DEMO] Cita pendiente - ejemplo 02',
           'PENDIENTE'
    UNION ALL
    SELECT '83456789',
           DATE_ADD(NOW(6), INTERVAL 2 DAY),
           '[DEMO] Cita cancelada - ejemplo 03',
           'CANCELADA'
) AS demo
JOIN pacientes paciente
    ON paciente.dni = '00000000'
   AND paciente.nombres = 'Paciente Demo'
   AND paciente.apellidos = 'Prueba'
   AND paciente.activo = 1
JOIN medicos medico
    ON medico.dni = demo.medico_dni
   AND medico.activo = 1
WHERE NOT EXISTS (
    SELECT 1
    FROM citas existente
    WHERE existente.motivo = demo.motivo
);

INSERT INTO atenciones (
    cita_id,
    fecha_atencion,
    sintomas,
    observaciones,
    estado
)
SELECT cita.id,
       NOW(6),
       'Registro ficticio de demostración',
       'Datos simulados; no corresponden a una atención clínica real.',
       'ATENDIDA'
FROM citas cita
WHERE cita.motivo = '[DEMO] Cita atendida - ejemplo 01'
  AND NOT EXISTS (
      SELECT 1
      FROM atenciones existente
      WHERE existente.cita_id = cita.id
  );

SELECT
    (SELECT COUNT(*)
     FROM citas
     WHERE motivo = '[DEMO] Cita atendida - ejemplo 01'
       AND estado = 'ATENDIDA') AS citas_atendidas,
    (SELECT COUNT(*)
     FROM citas
     WHERE motivo = '[DEMO] Cita pendiente - ejemplo 02'
       AND estado = 'PENDIENTE') AS citas_pendientes,
    (SELECT COUNT(*)
     FROM citas
     WHERE motivo = '[DEMO] Cita cancelada - ejemplo 03'
       AND estado = 'CANCELADA') AS citas_canceladas;
