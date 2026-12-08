//1
SELECT COUNT(*)"Nº total de sesiones"
FROM sesiones;

//2
SELECT COUNT(*)"Nº sesiones 2020"
FROM sesiones 
WHERE TO_CHAR(fecha,'yy')='20';

//3
SELECT ip"Ordenador",COUNT (ip)"Nº sesiones"
FROM sesiones
GROUP BY ip
ORDER BY COUNT (ip);

//4
SELECT ip"Ordenador",COUNT (ip)"Nº sesiones"
FROM sesiones
HAVING COUNT (ip)>=6
GROUP BY ip
ORDER BY COUNT (ip);

//5
SELECT ordenadores.ip"Ordenadores",ordenadores.marca"Marca",ordenadores.modelo"Modelo",COUNT (sesiones.ip)"Nº de sesiones"
FROM ordenadores,sesiones
WHERE ordenadores.ip=sesiones.ip AND TO_CHAR(fecha,'yy')='20'
GROUP BY ordenadores.ip,ordenadores.marca,ordenadores.modelo
ORDER BY COUNT (sesiones.ip);

//6
SELECT ordenadores.ip"Ordenadores",ordenadores.marca"Marca",ordenadores.modelo"Modelo",COUNT (sesiones.ip)"Nº de sesiones"
FROM ordenadores,sesiones
WHERE ordenadores.ip=sesiones.ip AND TO_CHAR(fecha,'yy')='20'
HAVING COUNT (sesiones.ip)>=2
GROUP BY ordenadores.ip,ordenadores.marca,ordenadores.modelo
ORDER BY COUNT (sesiones.ip);

//7
SELECT marca,SUM(hd)"HD TOTAL",TO_CHAR(AVG(hd),'999.99')"HD MEDI"
FROM ordenadores
GROUP BY marca
ORDER BY marca;

//8
SELECT sesiones.ip,alumnos.apellidos,alumnos.nombre,ordenadores.marca,ordenadores.modelo, duracion"DURACION TOTAL"
FROM sesiones,alumnos,ordenadores,programas
WHERE alumnos.dni=sesiones.dni AND sesiones.ip=ordenadores.ip AND alumnos.dni='11111111A' AND ordenadores.marca='ACER' AND tipo_pro='BD'
GROUP BY sesiones.ip,alumnos.apellidos,alumnos.nombre,ordenadores.marca,ordenadores.modelo,duracion;

//9
SELECT MIN(velocidad)"VELOCIDAD MINIMA"
FROM ordenadores;

//10
SELECT alumnos.apellidos,alumnos.nombre,ordenadores.marca,COUNT (sesiones.ip)"NUM SESIONES"
FROM alumnos,ordenadores,sesiones
WHERE alumnos.dni=sesiones.dni AND sesiones.ip = ordenadores.ip
GROUP BY apellidos,alumnos.nombre,marca
ORDER BY apellidos,marca;
//11
SELECT MAX(duracion)"DURACION MAXIMA"
FROM sesiones;

//12
SELECT SUM(duracion)"DURACION ACUMULADA POR ALUMNO"
FROM sesiones
GROUP BY dni
ORDER BY 1;

//13
SELECT MAX(SUM(duracion))"DURACION ACUMULADA POR ALUMNO"
FROM sesiones
GROUP BY dni;

//14
SELECT alumnos.dni,alumnos.apellidos|| ' , '||alumnos.nombre"NOMBRE COMPLETO",SUM(duracion)"DURACION ACUMULADA"
FROM alumnos,sesiones
WHERE sesiones.dni=alumnos.dni
GROUP BY alumnos.dni,alumnos.apellidos||' , '||alumnos.nombre
ORDER BY 3;

//15
SELECT alumnos.dni,alumnos.apellidos|| ' , '||alumnos.nombre"NOMBRE COMPLETO",SUM(duracion)"DURACION ACUMULADA"
FROM alumnos,sesiones
WHERE sesiones.dni=alumnos.dni
HAVING SUM(duracion)>800
GROUP BY alumnos.dni,alumnos.apellidos||' , '||alumnos.nombre
ORDER BY 3;

//16
SELECT a.dni,a.apellidos|| ' , '||a.nombre"NOMBRE COMPLETO",SUM(duracion)"DURACION ACUMULADA"
FROM alumnos a,sesiones s
WHERE s.dni=a.dni
GROUP BY a.dni,a.apellidos,a.nombre
HAVING SUM(duracion)=(SELECT MAX(SUM(duracion))
                        FROM alumnos a,sesiones s
                        WHERE a.dni=s.dni
                        GROUP BY a.dni);

//17                        
SELECT DISTINCT alumnos.dni,alumnos.nombre,alumnos.apellidos,alumnos.email,alumnos.f_nacimiento
FROM alumnos,sesiones
WHERE sesiones.dni=alumnos.dni AND alumnos.dni NOT LIKE '11111111A' AND sesiones.ip IN(SELECT ip
                                                                                        FROM sesiones
                                                                                        WHERE dni='11111111A')
ORDER BY alumnos.dni;
                    
//18
//Las 3 consultas seleccionas a los alumnos que han trabajado mas de 800 minutos en un ordenador
SELECT s.dni, a.nombre, a.apellidos
FROM sesiones s, alumnos a
WHERE s.dni = a.dni
GROUP BY s.dni, a.nombre, a.apellidos
HAVING SUM (duracion) > 800
ORDER BY 1;

SELECT a.dni, a.nombre, a.apellidos
FROM alumnos a
WHERE a.dni IN (SELECT s.dni
                FROM sesiones s
                GROUP BY s.dni
                HAVING SUM(duracion)> 800)
ORDER BY 1;

SELECT a.dni, a.nombre, a.apellidos
FROM alumnos a
WHERE (SELECT SUM(duracion)
        FROM sesiones s
        WHERE a.dni = s.dni) > 800
ORDER BY 1;

//19
SELECT  a1.dni,a2.dni
FROM alumnos a1,alumnos a2
WHERE (SELECT COUNT(dni)
        FROM sesiones
        WHERE a1.dni=sesiones.dni)=(SELECT COUNT(dni)
                                    FROM sesiones
                                    WHERE a2.dni=sesiones.dni)
AND a1.dni <> a2.dni AND a1.dni<a2.dni;

//20
SELECT a1.apellidos||', '||a1.nombre"APELLIDOS Y NOMBRE 1",a2.apellidos||' , '||a2.nombre"APELLIDOS Y NOMBRE 2"
FROM alumnos a1,alumnos a2
WHERE (SELECT COUNT(DISTINCT programas.cod_pro)
        FROM programas,sesiones
        WHERE programas.cod_pro=sesiones.cod_pro AND a1.dni=sesiones.dni)=(SELECT COUNT(DISTINCT programas.cod_pro)
                                                                            FROM programas,sesiones
                                                                            WHERE programas.cod_pro=sesiones.cod_pro AND a2.dni=sesiones.dni)
AND a1.apellidos<a2.apellidos;

//21
SELECT alumnos.dni, alumnos.nombre, alumnos.apellidos, alumnos.email,alumnos.f_nacimiento
FROM alumnos
WHERE  NOT EXISTS (  (SELECT cod_pro 
                      FROM sesiones
                      WHERE sesiones.dni = alumnos.dni)
                MINUS(SELECT programas.cod_pro
                      FROM programas
                      WHERE programas.tipo_pro = 'OFIMATICA'));                                                            

//22
SELECT DISTINCT alumnos.dni, alumnos.nombre, alumnos.apellidos,alumnos.email, alumnos.f_nacimiento
FROM alumnos
WHERE NOT EXISTS ((SELECT cod_pro
                   FROM programas
                   WHERE programas.tipo_pro = 'OFIMATICA')
                MINUS
                   (SELECT cod_pro
                   FROM sesiones
                   WHERE sesiones.dni = alumnos.dni));
                   
//23
SELECT alumnos.dni, alumnos.nombre, alumnos.apellidos, alumnos.email,alumnos.f_nacimiento
FROM alumnos
WHERE NOT EXISTS ((SELECT lab
                   FROM ordenadores)
             MINUS
                  (SELECT lab
                   FROM sesiones,ordenadores
                   WHERE alumnos.dni=sesiones.dni AND sesiones.ip=ordenadores.ip));

//24
SELECT *
FROM alumnos 
WHERE NOT EXISTS ((SELECT ordenadores.lab
                    FROM ordenadores,sesiones
                    WHERE ordenadores.ip=sesiones.ip AND sesiones .dni=alumnos.dni)
                MINUS
                 (SELECT ordenadores.lab
                 FROM ordenadores
                 WHERE ordenadores.marca='DELL'));
                
