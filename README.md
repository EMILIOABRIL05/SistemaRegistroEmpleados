# Sistema de Registro de Empleados

Aplicacion de escritorio desarrollada en Java Swing para gestionar empleados, controlar asistencia y generar reportes. El sistema trabaja con MySQL/XAMPP y esta preparado para ejecutarse desde NetBeans.

## Funcionalidades

- Inicio de sesion con perfiles de administrador y empleado.
- CRUD de empleados solo para administrador.
- Registro de asistencia con marcaciones reales:
  - entrada
  - salida a almuerzo
  - regreso de almuerzo
  - salida final
- Calculo de atrasos, salidas anticipadas, descuentos y horas trabajadas.
- Empleados de tiempo completo con sueldo mensual fijo.
- Empleados de tiempo parcial con pago por horas, maximo 8 horas diarias.
- Consulta de asistencias del empleado autenticado.
- Reportes con JasperReports.
- Registro facial opcional con OpenCV/JavaCV y modelo LBPH.

## Base de datos

El script principal esta en:

```text
script_bd.sql
```

Base usada por defecto:

```text
sistema_empleados
```

Conexion por defecto:

```text
127.0.0.1:3307
usuario: root
password:
```

La clase de conexion esta en:

```text
src/sistema/dao/Conexion.java
```

## Como ejecutar

1. Abrir el proyecto en NetBeans.
2. Iniciar MySQL desde XAMPP en el puerto `3307`.
3. Ejecutar `script_bd.sql` en phpMyAdmin o MySQL.
4. Verificar que las librerias de la carpeta `lib/` esten en el classpath del proyecto.
5. Ejecutar el proyecto. La clase principal es:

```text
sistema.view.FrmLogin
```

Usuario administrador de prueba:

```text
1800000000
admin123
```

## Carpetas importantes

```text
lib/                         Librerias necesarias para ejecutar
recursos/clasificadores/     Haar Cascade para detectar rostros
recursos/rostros/            Muestras faciales locales (no se suben)
recursos/modelos/            Modelo LBPH local (no se sube)
src/sistema/                 Version activa del sistema
```

Los rostros y modelos entrenados se generan en cada computadora, por privacidad y porque dependen de la camara/luz de cada usuario.
