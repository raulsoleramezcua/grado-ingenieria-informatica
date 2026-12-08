//1
//Aqui ejecuto la pr1 para que la tabla esté igual que antes

//2
CREATE OR REPLACE VIEW alumnos_2000 AS
SELECT dni,nombre,apellidos,email,f_nacimiento
FROM alumnos
WHERE TO_CHAR(f_nacimiento,'yy')='00';

SELECT * FROM alumnos_2000 ORDER BY f_nacimiento;

//3
INSERT INTO alumnos_2000 VALUES('11111111A','CARLOS','PLA VIVES','carlospla555@hotmail.com','15/03/00');
//ERROR:Debido a que se esta intentando insertar un alumno con una clave primaria que ya está en la tabla(dni repetido)
INSERT INTO alumnos_2000 VALUES('77777777G','GEMA','RAMIRO ALVES',NULL,'10/04/00');
//ERROR:Se está intentando insertar un alumno con email NULL
INSERT INTO alumnos_2000 VALUES('88888888G','LOLA',NULL,'gemita587@gmail.com','10/04/00');
//ERROR:Se está intenando insertar un alumno con apellidos NULL
INSERT INTO alumnos_2000 VALUES('99999999I','JESUS','NAVIO YECLA',NULL,'10/04/01');
//ERROR:Se está intendando insertar un alumno con email NULL
INSERT INTO alumnos_2000 VALUES('99999999I','CARLOS','PLA VIVES','carlospla555@hotmail.com','15/03/00');
//Esta sesion no da error debido a que no inserta la clave primaria repetida y niguno de sus atributos es NULL
SELECT * FROM alumnos;
SELECT * FROM alumnos_2000;

//4
CREATE OR REPLACE VIEW sesiones_por_ordenador AS SELECT o.ip,o.marca,o.modelo,COUNT(s.ip)"NUM_SESIONES"
FROM ordenadores o,sesiones s
WHERE o.ip=s.ip
GROUP BY o.ip,o.marca,o.modelo,s.ip;

SELECT * FROM sesiones_por_ordenador ORDER BY num_sesiones,marca;

//5
SELECT *
FROM sesiones_por_ordenador
WHERE  num_sesiones=(SELECT MAX(num_sesiones)
                        FROM sesiones_por_ordenador);
