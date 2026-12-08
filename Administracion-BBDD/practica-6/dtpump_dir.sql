CREATE DATABASE LINK lachimba_link
CONNECT TO GI429
IDENTIFIED BY GI2462
USING 'alias_lachimba';

SELECT * FROM account@lachimba_link;

CREATE DIRECTORY dtpump_dir AS 'c:\dtpump';

GRANT READ,WRITE ON DIRECTORY dtpump_dir
TO GI429;

