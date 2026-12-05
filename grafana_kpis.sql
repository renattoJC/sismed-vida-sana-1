USE sismed_vida_sana;

CREATE OR REPLACE VIEW grafana_kpi_citas_diarias AS
SELECT
    DATE(c.fecha_hora) AS fecha,
    COUNT(c.id) AS citas_programadas,
    SUM(CASE WHEN a.id IS NOT NULL THEN 1 ELSE 0 END) AS citas_con_atencion,
    ROUND(
        100.0 * SUM(CASE WHEN a.id IS NOT NULL THEN 1 ELSE 0 END)
        / NULLIF(COUNT(c.id), 0),
        2
    ) AS porcentaje_atencion_registrada
FROM citas c
LEFT JOIN atenciones a ON a.cita_id = c.id
WHERE c.fecha_hora <= CURRENT_TIMESTAMP
  AND UPPER(c.estado) <> 'CANCELADA'
GROUP BY DATE(c.fecha_hora);

CREATE OR REPLACE VIEW grafana_kpi_pacientes_diarios AS
SELECT
    DATE(fecha_registro) AS fecha,
    COUNT(*) AS pacientes_nuevos
FROM pacientes
GROUP BY DATE(fecha_registro);

CREATE OR REPLACE VIEW grafana_kpi_ingresos_diarios AS
SELECT
    DATE(fecha_pago) AS fecha,
    COUNT(*) AS pagos_cobrados,
    SUM(monto) AS monto_cobrado
FROM pagos
WHERE UPPER(estado) = 'PAGADO'
GROUP BY DATE(fecha_pago);
