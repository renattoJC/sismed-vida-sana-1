# SISMED Vida Sana: pruebas automatizadas, métricas y KPIs

Este documento describe los diez casos automatizados de pacientes y autorización, cómo ejecutar las pruebas y qué métricas/KPIs están definidos actualmente en el proyecto. Distingue las pruebas en H2, la base MySQL de QA, las métricas técnicas de Actuator y los KPIs de negocio consultados por Grafana.

## 1. Pruebas automatizadas

Los casos `CP-001` a `CP-010` están implementados en `src/test/java/com/vidasana/sismed/PacienteValidationSecurityIntegrationTest.java`.

| ID | Escenario | Resultado esperado y verificación |
|---|---|---|
| CP-001 | Registrar paciente con datos válidos | HTTP 200; el DNI aparece en la respuesta y aumenta en uno el total de pacientes. |
| CP-002 | DNI con menos de ocho dígitos | HTTP 400; no se guarda el paciente. |
| CP-003 | DNI con más de ocho dígitos | HTTP 400; no se guarda el paciente. |
| CP-004 | DNI con letras | HTTP 400; no se guarda el paciente. |
| CP-005 | DNI vacío | HTTP 400; no se guarda el paciente. |
| CP-006 | Nombres vacíos | HTTP 400; no se guarda el paciente. |
| CP-007 | Teléfono con formato inválido | HTTP 400; no se guarda el paciente. |
| CP-008 | Correo electrónico inválido | HTTP 400; no se guarda el paciente. |
| CP-009 | DNI duplicado | HTTP 400; no se registra un segundo paciente con ese DNI. |
| CP-010 | Médico intenta eliminar un usuario | HTTP 403; no se invoca el servicio de usuarios. |

Los casos CP-002 a CP-009 comprueban que los datos inválidos no aumentan el total de pacientes. CP-010 comprueba el rechazo por autorización, no una validación de datos.

### Ejecutar solo estos diez casos

Desde PowerShell, en la carpeta que contiene `pom.xml`:

```powershell
.\mvnw.cmd -Dtest=PacienteValidationSecurityIntegrationTest test
```

La prueba CP-002 imprime la respuesta HTTP para que se pueda observar `Status = 400` en la consola. Este `400` es el resultado esperado ante un DNI inválido; por eso la prueba pasa y Maven puede terminar en `BUILD SUCCESS`.

Para ejecutar todo el conjunto de pruebas y empaquetar el proyecto:

```powershell
.\mvnw.cmd clean verify
```

En Windows, detén antes las aplicaciones SISMED que estén ejecutando el JAR; de lo contrario, el sistema puede bloquear el archivo durante `clean`. Maven guarda los resultados de Surefire en `target/surefire-reports`.

### Aislamiento de las pruebas

La clase activa el perfil `test`, configurado con H2 en memoria y `create-drop`. Por eso, los casos automatizados:

- No se conectan a MySQL QA.
- No leen ni modifican los pacientes guardados manualmente en QA.
- Preparan un contexto aislado y reproducible para cada ejecución.

QA se inicia con el perfil `qa`, usa MySQL y el puerto `8085`. Las pruebas manuales en QA y las pruebas automatizadas son verificaciones distintas.

## 2. KPIs de ejecución de pruebas

Estos indicadores resumen una ejecución de pruebas Maven; no son métricas de disponibilidad o rendimiento de producción.

| KPI | Cómo se calcula | Cómo interpretarlo |
|---|---|---|
| Casos ejecutados | `Tests run` informado por Surefire | Número de pruebas que llegaron a ejecutarse. En la ejecución dirigida de esta clase se espera 10. |
| Tasa de aprobación | `pruebas exitosas / casos ejecutados × 100` | Porcentaje de casos que cumplieron sus aserciones. Una ejecución comprobada de esta clase obtuvo 10/10 = 100 %. |
| Tasa de fallos | `Failures / casos ejecutados × 100` | Porcentaje de aserciones con resultado diferente del esperado. El objetivo es 0 %. |
| Tasa de errores | `Errors / casos ejecutados × 100` | Porcentaje de pruebas interrumpidas por excepciones o problemas de ejecución. El objetivo es 0 %. |
| Pruebas omitidas | `Skipped` informado por Surefire | Casos que no se ejecutaron. Para esta clase se espera 0. |
| Duración | Tiempo de la clase indicado por Surefire | Tiempo observado de ejecución; puede variar entre equipos y ejecuciones. |
| Rechazo de entradas inválidas | Casos CP-002 a CP-009 rechazados / 8 × 100 | Verifica que las ocho entradas inválidas o duplicadas reciban HTTP 400 y no se persistan. |
| Protección de autorización | Casos de acceso denegado aprobados / casos de acceso denegado × 100 | CP-010 verifica que el médico no pueda ejecutar una operación reservada al administrador. |

**Resultado registrado al preparar este documento:** 10 casos ejecutados, 0 fallos, 0 errores, 0 omitidos y 100 % de aprobación. La duración es una medición de esa ejecución, no un tiempo garantizado.

No se calcula cobertura de código: el proyecto debe tener un informe de cobertura configurado (por ejemplo, JaCoCo) antes de presentar ese KPI.

## 3. Métricas técnicas de Actuator

Actuator y Micrometer exponen métricas técnicas de la aplicación. La configuración actual varía por perfil:

| Perfil | Endpoints expuestos |
|---|---|
| Local (`application.properties`) | `health`, `metrics`, `prometheus` |
| QA (`application-qa.properties`) | Solo `health` |
| Producción (`application-prod.properties`) | Solo `health` |

En la configuración local:

- `GET /actuator/health` informa el estado general. Un `UP` indica que los componentes de salud consultados están disponibles; no es por sí solo un SLA de disponibilidad.
- `GET /actuator/metrics` lista los nombres de las métricas disponibles y requiere un usuario administrador.
- `GET /actuator/metrics/{nombre}` consulta una métrica individual, si existe en esa ejecución.
- `GET /actuator/prometheus` entrega métricas en formato compatible con Prometheus; la configuración de seguridad actual permite ese endpoint sin iniciar sesión.

Ejemplos de indicadores técnicos que se pueden buscar en `/actuator/metrics` cuando estén registrados por la aplicación:

| Indicador | Qué mide | Uso como KPI |
|---|---|---|
| `http.server.requests` | Cantidad y duración de solicitudes HTTP, con dimensiones como ruta y estado cuando estén disponibles | Comparar volumen, tiempos de respuesta y respuestas 4xx/5xx. El percentil 95 solo debe reportarse si está habilitada la configuración de histogramas/percentiles. |
| `jvm.memory.used` | Memoria utilizada por áreas de la JVM | Observar consumo y tendencia; no significa por sí sola que exista una fuga de memoria. |
| `process.uptime` | Tiempo desde que inició el proceso | Confirmar cuánto lleva activa la instancia; no equivale a disponibilidad histórica. |
| `system.cpu.usage` | Uso de CPU del proceso/sistema, según los medidores disponibles | Observar carga durante una prueba; el valor puede expresarse como fracción y variar según el sistema operativo. |

Los nombres exactos disponibles se deben confirmar consultando `/actuator/metrics`; no se deben presentar valores que no hayan sido medidos. El perfil QA actual expone únicamente `health`, por lo que `metrics` y `prometheus` no están disponibles en `8085` con la configuración vigente.

## 4. KPIs de negocio para Grafana

El archivo `grafana_kpis.sql` crea tres vistas MySQL que pueden servir como fuente de paneles de Grafana. Las vistas calculan datos de negocio; no son las mismas métricas técnicas de Actuator ni indicadores generados por las pruebas automatizadas.

| Vista | KPI | Cómo funciona |
|---|---|---|
| `grafana_kpi_citas_diarias` | Citas programadas | Cuenta citas cuya fecha/hora es anterior o igual al momento actual y cuyo estado no es `CANCELADA`, agrupadas por día. Por ese filtro, no cuenta citas futuras. |
| `grafana_kpi_citas_diarias` | Citas con atención | Cuenta las filas resultantes de citas que tienen una atención asociada (`atenciones.id` no nulo). |
| `grafana_kpi_citas_diarias` | Porcentaje de atención registrada | `citas con atención / citas programadas × 100`, redondeado a dos decimales. Si no hay citas en el denominador, SQL devuelve `NULL` para evitar división por cero. |
| `grafana_kpi_pacientes_diarios` | Pacientes nuevos | Cuenta pacientes por la fecha de `fecha_registro`. La vista no filtra por estado activo. |
| `grafana_kpi_ingresos_diarios` | Pagos cobrados | Cuenta pagos cuyo estado, convertido a mayúsculas, es `PAGADO`, agrupados por `fecha_pago`. |
| `grafana_kpi_ingresos_diarios` | Monto cobrado | Suma `monto` de los pagos `PAGADO` por fecha de pago. |

### Precaución con la base de datos

El SQL contiene `USE sismed_vida_sana` y usa `CREATE OR REPLACE VIEW`. Está dirigido a esa base y reemplaza las vistas con esos nombres si ya existen. No lo ejecutes contra QA o producción sin confirmar primero el destino. Para QA se tendría que adaptar explícitamente la base y validar los datos/esquema de esa instancia.

El repositorio contiene estas vistas SQL, pero eso no demuestra que exista un dashboard Grafana conectado ni que Prometheus esté recolectando datos. Para afirmar que un panel funciona, hay que comprobar la fuente de datos, la consulta y los valores en Grafana.

## 5. Guion breve para la exposición

> “Implementé diez pruebas automatizadas para validar el registro de pacientes y una regla de autorización. Las pruebas verifican respuestas HTTP, persistencia y rechazo de datos inválidos. En la ejecución dirigida pasaron los diez casos; el 400 ante un DNI inválido es esperado, no un fallo. Estas pruebas usan H2 aislada y no modifican MySQL QA. Además, el proyecto tiene métricas técnicas de Actuator según el perfil y tres vistas SQL para KPIs de citas, pacientes nuevos e ingresos. Los KPIs son distintos: unos miden el resultado de pruebas, otros la operación de la aplicación y otros la actividad del negocio.”

## 6. Prompt para solicitar un informe de exposición

```text
Elabora un informe en español, claro y apto para una exposición universitaria, sobre las pruebas automatizadas y los KPIs del proyecto SISMED Vida Sana. Basa el informe únicamente en los documentos y evidencias adjuntos; no inventes resultados, endpoints, dashboards ni mediciones.

Incluye:
1. Objetivo y alcance de las pruebas automatizadas.
2. Una matriz con los casos CP-001 a CP-010: escenario, datos relevantes, resultado HTTP esperado y criterio de aprobación.
3. Explicación de por qué HTTP 400 es el resultado correcto para una entrada inválida y por qué la prueba puede terminar en BUILD SUCCESS.
4. Diferencia entre pruebas con H2, pruebas manuales en MySQL QA y métricas de la aplicación.
5. KPIs de ejecución de pruebas, sus fórmulas y el resultado observado. Señala que una ejecución dirigida obtuvo 10 casos aprobados, 0 fallos, 0 errores y 0 omitidos; no inventes cobertura de código.
6. Métricas de Actuator disponibles por perfil y limitaciones: QA y producción exponen actualmente solo health; la configuración local también expone metrics y prometheus.
7. KPIs de negocio definidos en grafana_kpis.sql: citas y porcentaje de atención, nuevos pacientes e ingresos/pagos. Explica las fórmulas y filtros reales del SQL, y advierte que la vista de citas excluye citas futuras.
8. Limitaciones y recomendaciones, distinguiendo lo que está implementado de lo que tendría que configurarse o medirse todavía. No afirmes que existe un dashboard Grafana operativo si no hay evidencia.
9. Un guion oral de 3 a 5 minutos y posibles preguntas del profesor con respuestas breves.

Usa lenguaje sencillo, define términos como H2, HTTP 400, Actuator y KPI, y mantén una separación explícita entre resultados comprobados y propuestas.
```
