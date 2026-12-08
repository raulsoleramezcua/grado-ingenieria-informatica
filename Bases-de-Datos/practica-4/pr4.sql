//1
INSERT INTO sesiones (SELECT dni,ip,50,cod_pro,'14-ABR-2021'
                        FROM sesiones
                        WHERE fecha = '17-FEB-2021');
COMMIT;

//2
UPDATE sesiones s
SET s.duracion = (SELECT AVG(s2.duracion)
                    FROM sesiones s2
                    WHERE s2.cod_pro = s.cod_pro)
WHERE EXISTS(SELECT *
                FROM ordenadores o
                WHERE o.ip = s.ip AND o.lab = 2);
COMMIT;

//3
UPDATE ordenadores o
SET o.hd = (SELECT COUNT(s.ip)*10
            FROM sesiones s
            WHERE s.ip = o.ip)
WHERE o.hd IS NULL;
COMMIT;

//4
UPDATE ordenadores
SET velocidad = velocidad*0.9
WHERE ip IN (SELECT ord.ip
                FROM ordenadores ord, sesiones s
                WHERE ord.ip = s.ip
                GROUP BY  ord.ip
HAVING COUNT(DISTINCT s.dni) = 3);
COMMIT;

//5
DELETE FROM sesiones s
WHERE s.fecha > '01-01-2020' AND s.ip NOT IN (SELECT s.ip
                                                FROM ordenadores ord
                                                WHERE s.ip = ord.ip AND ord.marca = 'DELL');
COMMIT;                              

//Comprobaciones
SELECT * FROM alumnos ORDER BY 1;

SELECT * FROM ordenadores ORDER BY 1;

SELECT * FROM programas ORDER BY 1;

SELECT * FROM sesiones ORDER BY 1,2,5;
