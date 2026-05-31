# SistemaEmpleados - Entrega

## 1. Importar base en phpMyAdmin
1. Abrir `http://localhost/phpmyadmin`.
2. Ir a **Importar**.
3. Seleccionar `script_bd.sql`.
4. Ejecutar. El script crea `sistema_empleados`, tablas, indices, llaves foraneas y datos de prueba.

Usuarios de prueba:
- Admin: cedula `1800000000`, contrasena `admin123`.
- Empleados: cedulas `1800000001` a `1800000010`, contrasena `emp123`.

## 2. Librerias para NetBeans Ant
Agregar en **Project Properties -> Libraries -> Add JAR/Folder**:
- MySQL Connector/J: `mysql-connector-j-8.x.x.jar`.
- No se necesita OpenCV.
- No se necesita JasperReports para compilar esta version funcional.
- Los reportes se generan como HTML desde Java puro en `reportes/generados`.
- El reconocimiento facial queda como simulacion academica por comparacion de imagenes JPG/PNG con hash perceptual.

Archivos faciales simulados:
- Muestras: `recursos/rostros/CEDULA/rostro_1.png`.
- Modelo: `recursos/modelos/modelo_hash.txt`.

## 3. Reportes
Los `.jrxml` base estan en `reportes/` por si deseas redisenarlos con JasperReports despues.
La version funcional actual genera reportes HTML sin librerias externas.

Parametros:
- `cedula`: `java.lang.String`
- `mes`: `java.lang.Integer`
- `anio`: `java.lang.Integer`

Campos tiempo completo:
- `empleado`, `cedula`, `fecha`, `hora_entrada`, `hora_salida`, `minutos_atraso`, `minutos_salida_anticipada`, `descuento_total`, `sueldo_base`, `sueldo_neto`

Campos tiempo parcial:
- `empleado`, `cedula`, `fecha`, `hora_entrada`, `hora_salida`, `horas_trabajadas`, `tarifa_hora`, `total_a_pagar`

Si prefieres el wizard:
1. New File -> Report Wizard / JasperReport.
2. Crear `ReporteTiempoCompleto.jrxml` y `ReporteTiempoParcial.jrxml`.
3. Usar las consultas dentro de cada `.jrxml`.
4. Probar con cedula `1800000001`, mes `5`, anio `2026` para tiempo completo.
5. Probar con cedula `1800000006`, mes `5`, anio `2026` para tiempo parcial.

## 4. Reconocimiento facial sin OpenCV
Arquitectura:
1. Registro: el administrador selecciona varias imagenes JPG/PNG del rostro del empleado.
2. Entrenamiento: Java calcula un hash perceptual de cada imagen y guarda `modelo_hash.txt`.
3. Reconocimiento: el usuario selecciona una imagen de prueba.
4. Autenticacion: compara hashes, acepta solo si la distancia/confianza es menor o igual al umbral.
5. Sesion: busca empleado y usuario activo, luego abre menu segun rol.

Importante:
- Esta version no abre camara ni detecta rostro real.
- Es una simulacion funcional, simple y defendible como alternativa sin OpenCV.
- El login normal siempre funciona.

## 5. Pruebas manuales
- Login admin: `1800000000/admin123`.
- Login empleado: `1800000001/emp123`.
- Crear empleado desde Gestion empleados.
- Editar empleado seleccionado.
- Desactivar empleado seleccionado.
- Registrar entrada normal antes o a las 08:00.
- Registrar entrada con atraso despues de las 08:00.
- Registrar salida normal a las 17:00.
- Registrar salida anticipada antes de la salida esperada.
- Consultar asistencia con fecha `2026-05-18`.
- Generar reporte tiempo completo con `1800000001`, mes `5`, anio `2026`.
- Generar reporte tiempo parcial con `1800000006`, mes `5`, anio `2026`.
- Registrar rostro: buscar cedula, iniciar camara, capturar 25 muestras.
- Entrenar modelo facial.
- Login facial exitoso con empleado registrado.
- Login facial fallido con rostro no registrado.
- OpenCV no configurado: debe mostrar “Modulo de reconocimiento facial no configurado”.
- Modelo no entrenado: debe mostrar “Primero registre rostros y entrene el modelo”.

## 6. Division por integrantes
- Persona 1: `script_bd.sql`, `ConexionDB.java`, `UsuarioDAO.java`, `EmpleadoDAO.java`.
- Persona 2: `FormLogin.java`, `FormPrincipalAdmin.java`, `FormPrincipalEmpleado.java`, `Sesion.java`.
- Persona 3: `FormGestionEmpleados.java`, `FormAgregarEmpleado.java`, `FormEditarEmpleado.java`.
- Persona 4: `FormRegistroAsistencia.java`, `AsistenciaDAO.java`, `CalculadoraDescuentos.java`, `RelojThread.java`.
- Persona 5: `FormReportes.java`, `ReporteManager.java`, reportes `.jrxml`.
- Persona 6: `FormConsultaAsistencia.java`, `FormRegistroRostro.java`, integracion, pruebas y reconocimiento facial.
