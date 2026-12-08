CREATE VIEW vista_saldo
AS SELECT DISTINCT c.dni DNI, SUM(a.balance) BALANCE
FROM Client c, "Cli-Acc" ca, account a
WHERE c.dni = ca.client_dni AND ca.ING_Account_id = a.id
GROUP BY c.dni;