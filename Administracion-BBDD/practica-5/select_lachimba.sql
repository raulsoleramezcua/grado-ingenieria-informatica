CREATE TABLE client_vip_dni(
    DNI            VARCHAR2 (9 CHAR) NOT NULL
);


INSERT INTO client_vip_dni VALUES('77691602V');
INSERT INTO client_vip_dni VALUES('23506380G');
INSERT INTO client_vip_dni VALUES('702131945K');


SELECT lachimba_cli.dni
from CLIENT@lachimba_link lachimba_cli, client_vip_dni cvd
WHERE lachimba_cli.dni = cvd.dni
ORDER BY lachimba_cli.dni;


SELECT cvd.dni, lachimba_owner.name, (lachimba_owner.surname1||' '||lachimba_owner.surname2)"SURNAMES",
COUNT(lachimba_acc.balance)"ACCOUNTS",
SUM(lachimba_acc.balance)"TOTAL BALANCE"
FROM ACCOUNT@lachimba_link lachimba_acc, Cli_Acc@lachimba_link lachimba_ca, OWNER@lachimba_link lachimba_owner, client_vip_dni cvd
WHERE lachimba_ca.id=lachimba_acc.id AND lachimba_ca.client_dni=cvd.dni AND lachimba_ca.client_dni = lachimba_owner.dni
GROUP BY cvd.dni, lachimba_owner.name, lachimba_owner.surname1, lachimba_owner.surname2;