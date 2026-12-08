DROP TABLE saldo_fi;

CREATE TABLE saldo_fi (
    cod_fi SMALLINT NOT NULL CONSTRAINT pk_saldo_fi PRIMARY KEY,
    saldo NUMBER(10, 2) CONSTRAINT nn_saldo_saldofi NOT NULL
);

CREATE OR REPLACE PROCEDURE carga_saldo_fi IS
    CURSOR fondos IS
        SELECT id FROM Fund;

    CURSOR inversiones IS
        SELECT Fund_id, operation, amount FROM OP_OSRFI;
BEGIN
    FOR fondo IN fondos LOOP
        INSERT INTO saldo_fi VALUES(fondo.id, 0);
    END LOOP;

    FOR inversion IN inversiones LOOP
        IF (inversion.operation = 'subscription') THEN
            UPDATE saldo_fi s SET s.saldo = s.saldo + inversion.amount
            WHERE s.cod_fi = inversion.Fund_id;
        ELSIF (inversion.operation = 'refund') THEN
            UPDATE saldo_fi s SET s.saldo = s.saldo - inversion.amount
            WHERE s.cod_fi = inversion.Fund_id;
        END IF;
    END LOOP;

    COMMIT;
END;
/

BEGIN
    carga_saldo_fi();
END;
