/*apartado a*/
CREATE OR REPLACE FUNCTION CLIENTE_TRAMO_EDAD (Cdni IN CLIENT.DNI%TYPE)
RETURN NUMBER IS
edad NUMBER;
BEGIN
	SELECT ROUND((MONTHS_BETWEEN(sysdate, birthday_date)/12),1)
  INTO edad FROM CLIENT
	WHERE DNI = Cdni;

	IF edad >= 18 AND edad <= 29 THEN
		RETURN (1);
	END IF;
	IF edad >= 30 AND edad <= 45 THEN
		RETURN (2);
	END IF;
	IF edad >= 46 AND edad <= 59 THEN
		RETURN (3);
	END IF;
	IF edad >= 60 AND edad <= 100 THEN
		RETURN (4);
	END IF;
	RETURN -1;
END;

/*apartado c*/
CREATE VIEW mi_vista_tramo_edad AS
SELECT CLIENTE_TRAMO_EDAD(dni), AVG(CLIENTE_CAMBIO_SALDO(dni))
FROM CLIENT
GROUP BY CLIENTE_TRAMO_EDAD(dni);
/*Respuesta pregunta*/
/*
Para optimizar el proceso del calculo TRAMO_EDAD_CAMBIO_SALDO,hay que redifinir
la tabla cliente añadiendo a un atributo que tenga registrado el tramo al que pertenece el cliente, en vez
de tener que calcularlo con una función,de esta manera ahorramos muchos calculos,también sería conveniente
añadir en la tabla de cuenta, un atributo que tenga almacenado el tanto por ciento del mes,evitando también
calcularlo con una función.
*/

