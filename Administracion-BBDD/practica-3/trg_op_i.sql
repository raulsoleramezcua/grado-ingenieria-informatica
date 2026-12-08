CREATE OR REPLACE TRIGGER  trg_op_i
BEFORE INSERT ON op_i
FOR EACH ROW
DECLARE
  dinero op_i.amount%type;
  codigo op_i.cod_op%type;
BEGIN
  dinero := :new.amount;
  codigo := :new.cod_op;
  UPDATE account ac SET ac.balance=ac.balance+dinero
  WHERE ac.id = (SELECT o."Cli-Acc_id"
                 FROM Operation o
                 WHERE o.cod_op = codigo);

END;
/



