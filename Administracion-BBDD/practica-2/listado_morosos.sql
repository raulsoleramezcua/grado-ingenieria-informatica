BEGIN
    FOR cliente IN (SELECT dni, balance FROM vista_saldo)
    LOOP
        IF cliente.balance >= 0 THEN
            DBMS_OUTPUT.PUT_LINE('DNI : ' || cliente.dni || ' Defaulting: no');
        ELSE
            DBMS_OUTPUT.PUT_LINE('DNI : ' || cliente.dni || ' Defaulting: yes');
        END IF;
    END LOOP;
END;