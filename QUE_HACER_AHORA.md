# Que debes hacer ahora

## Obligatorio
1. Abrir phpMyAdmin.
2. Importar `script_bd.sql`.
3. En NetBeans, agregar solo esta libreria:
   - `mysql-connector-j-8.x.x.jar`
4. Ejecutar el proyecto.
5. Probar login:
   - Cedula: `1800000000`
   - Contrasena: `admin123`

## No debes crear mas clases
Ya estan creados:
- Modelos
- DAO
- Controladores
- Formularios Swing
- Reportes HTML
- Modulo facial simulado sin OpenCV

## Si quieres usar GUI Builder
Crea JFrame Form con los mismos nombres que estan en `GUI_BUILDER_INSTRUCCIONES.md`.
Pero para ejecutar el proyecto no hace falta: las clases `.java` ya funcionan.

## Como probar rostro sin OpenCV
1. Entra como administrador.
2. Abre `Registro rostro`.
3. Escribe cedula de empleado, por ejemplo `1800000001`.
4. Presiona `Buscar`.
5. Presiona `Seleccionar muestras`.
6. Elige varias fotos JPG/PNG de la misma persona.
7. Presiona `Entrenar modelo`.
8. Cierra sesion.
9. En login, presiona `Login rostro`.
10. Selecciona una imagen parecida a las muestras.

## Que librerias NO necesitas ahora
- No OpenCV.
- No DLL.
- No JasperReports.
- No Maven.
- No JavaFX.
- No Spring.
- No Hibernate.
