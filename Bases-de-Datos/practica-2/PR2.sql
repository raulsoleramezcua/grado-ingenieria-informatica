//1
SELECT *
FROM    sesiones
WHERE   fecha='10-10-2021';
//2
SELECT tipo_pro, nombre, cod_pro
FROM programas 
ORDER BY tipo_pro ASC,nombre DESC;
//3
SELECT DISTINCT fecha"Fechas año 2020"
FROM sesiones
WHERE TO_CHAR(fecha,'yy') = '20'
ORDER BY fecha ASC;
//4
SELECT TO_CHAR(fecha,'dd-mon-yyyy')"Fecha Sesion",duracion"Tiempo"
FROM sesiones
WHERE duracion BETWEEN 150 AND 200
ORDER BY fecha DESC,duracion ASC;
//5
SELECT ip,marca,modelo,hd,TO_CHAR(hd+hd*0.3,'999.99')"HD+30%"
FROM ordenadores
WHERE HD IS NOT NULL;
//6
SELECT  apellidos||', '||nombre"Apellidos y Nombre" ,f_nacimiento
FROM alumnos
WHERE apellidos LIKE '%GIL%' AND TO_CHAR(f_nacimiento,'yy')='01';
//7
SELECT *
FROM ordenadores
WHERE hd IS NULL;
//8
SELECT alumnos.dni, alumnos.apellidos, alumnos.nombre, sesiones.ip"Ordenadores", sesiones.duracion, programas.nombre"Nombre"
FROM sesiones,alumnos,programas
WHERE sesiones.dni=alumnos.dni AND sesiones.cod_pro=programas.cod_pro AND sesiones.duracion >=200
ORDER BY sesiones.duracion,programas.nombre;
//9
SELECT alumnos.dni, alumnos.apellidos, alumnos.nombre, sesiones.ip"Ordenadores", sesiones.duracion, programas.nombre"Nombre",ordenadores.lab"Laboratorio"
FROM sesiones,alumnos,programas,ordenadores
WHERE sesiones.dni=alumnos.dni AND sesiones.cod_pro=programas.cod_pro AND ordenadores.ip=sesiones.ip AND sesiones.duracion >=200
ORDER BY sesiones.duracion,programas.nombre;
//10
SELECT DISTINCT alumnos.email,ordenadores.marca,TO_CHAR(sesiones.fecha,'dd-mon-yyyy')"Ultima vez conectado"
FROM alumnos,ordenadores,sesiones
WHERE sesiones.ip=ordenadores.ip AND alumnos.dni=sesiones.dni AND TO_CHAR(fecha,'yyyy')>='2020'
ORDER BY ordenadores.marca;
