CREATE OR REPLACE TRIGGER trg_descubierto
BEFORE UPDATE OF balance ON ACCOUNT
FOR EACH ROW
DECLARE
    dinero_retirado NUMBER;
BEGIN
    IF (:new.balance < :old.balance) THEN
        dinero_retirado := :old.balance - :new.balance;
        IF (dinero_retirado > :old.balance * 1.10) THEN
            RAISE_APPLICATION_ERROR(
                -20000,
                'No se puede retirar una cantidad de dinero que supera el 110% del saldo actual'
            );
        END IF;
    END IF;
END;
