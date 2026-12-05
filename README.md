# SISMED Vida Sana

## Documentación técnica

Consulta la [documentación Javadoc](https://renattoJC.github.io/sismed-vida-sana-1/javadoc/).

La documentación se genera con Maven mediante:

```powershell
mvn javadoc:javadoc
```

El sitio publicado se actualiza automáticamente desde `docs/javadoc` al subir cambios a la rama `main`.

## Pruebas y preparación para producción

Ejecuta todas las pruebas y verifica que el proyecto pueda empaquetarse:

```powershell
.\mvnw.cmd clean verify
```

Las pruebas usan una base H2 aislada; no necesitan conectarse al MySQL de desarrollo ni modifican sus datos. Al subir cambios a `main` o abrir un pull request, GitHub Actions ejecuta este mismo ciclo y conserva el JAR generado como artefacto durante siete días. El flujo valida y empaqueta; todavía no publica automáticamente en un servidor.

La configuración local está en `src/main/resources/application.properties`. Para verificar cambios antes de producción se puede usar el perfil `qa`. Antes de iniciar la aplicación, importa [sismed_vida_sana_qa.sql](./sismed_vida_sana_qa.sql) desde phpMyAdmin; crea una base y tablas vacías de QA, no elimina tablas existentes ni copia datos de pacientes. QA escucha en el puerto `8085`, valida el esquema y requiere credenciales propias:

```powershell
$env:SPRING_PROFILES_ACTIVE = "qa"
$env:QA_DB_URL = "jdbc:mysql://127.0.0.1:3306/sismed_vida_sana_qa?serverTimezone=America/Lima"
$env:QA_DB_USERNAME = "usuario_qa"
$env:QA_DB_PASSWORD = "definir-fuera-del-repositorio"
java -jar .\target\sismed-vida-sana-0.0.1-SNAPSHOT.jar
```

Para producción se usa el perfil `prod`, que exige las variables `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`, valida el esquema existente y, por defecto, escucha solo en `127.0.0.1`. No guardes credenciales reales en archivos ni en Git. El mismo JAR se puede ejecutar con el perfil `qa` o `prod`; las conexiones y el puerto se seleccionan al iniciar la aplicación.

Ejemplo de inicio en PowerShell, una vez que el JAR esté en el servidor Windows y la base MySQL ya exista:

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:mysql://127.0.0.1:3306/sismed_vida_sana?serverTimezone=America/Lima"
$env:DB_USERNAME = "usuario_aplicacion"
$env:DB_PASSWORD = "definir-fuera-del-repositorio"
java -jar .\sismed-vida-sana-0.0.1-SNAPSHOT.jar
```

Para acceso desde otros equipos, define `SERVER_ADDRESS` según la red y protege el acceso con firewall y HTTPS mediante un proxy inverso. La configuración de un servicio permanente y el despliegue automático requieren confirmar el sistema operativo y la forma de acceso al servidor.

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
