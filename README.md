# SISMED Vida Sana

## Documentación técnica

Consulta la [documentación Javadoc](https://renattoJC.github.io/sismed-vida-sana-1/javadoc/).

La documentación se genera con Maven mediante:

```powershell
mvn javadoc:javadoc
```

El sitio publicado se actualiza automáticamente desde `docs/javadoc` al subir cambios a la rama `main`.

## Roles de acceso

El sistema acepta los roles `ADMINISTRADOR`, `MEDICO` y `SECRETARIA`. El administrador tiene acceso completo; médico tiene acceso al panel central y a los módulos de citas, atenciones y diagnósticos; secretaria tiene acceso a pacientes, médicos, citas, pagos, panel y reportes. El médico puede consultar la información de pacientes y la lista de médicos mediante las API necesarias para los flujos clínicos, pero no abrir los módulos de administración de pacientes ni médicos.

La sección **Usuarios y roles** está disponible en el panel para administradores. Desde allí se pueden consultar los usuarios registrados y crear nuevas cuentas. También se pueden crear mediante `POST /api/usuarios`, disponible solo para un administrador autenticado. El campo `rol` debe usar uno de los valores anteriores. Ejemplo de cuerpo:

```json
{
  "nombreUsuario": "medico1",
  "password": "cambiar-por-una-clave-segura",
  "nombreCompleto": "Nombre del médico",
  "rol": "MEDICO",
  "activo": true
}
```

La contraseña se guarda codificada y no se devuelve en las respuestas de la API.

## Monitoreo inicial

Spring Boot Actuator expone `/actuator/health` para comprobar el estado de la aplicación y la conexión a la base de datos. El endpoint muestra solo el estado general. Las métricas de JVM y HTTP están en `/actuator/metrics` y requieren una sesión de administrador. Prometheus puede recogerlas en `/actuator/prometheus`. Para este entorno local, la aplicación está limitada a `127.0.0.1`; mantén ese endpoint local y no lo expongas directamente en una red pública. No se exponen otros endpoints de Actuator.

Para iniciarlo manualmente en Windows, desde la carpeta que contiene `pom.xml`:

```cmd
mvnw.cmd spring-boot:run
```

Abre `http://localhost:8080/actuator/health` para verificar el estado. Inicia sesión como administrador y visita `http://localhost:8080/actuator/metrics` para consultar las métricas.
