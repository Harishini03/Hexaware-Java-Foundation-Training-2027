CREATE DATABASE IF NOT EXISTS day17_bank;
USE day17_bank;

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance BIGINT NOT NULL CHECK (balance >= 0)
) ENGINE=InnoDB;

INSERT INTO accounts(account_id, account_holder, balance) VALUES
(1001, 'Asha', 50000),
(1002, 'Bala', 25000)
ON DUPLICATE KEY UPDATE account_holder = VALUES(account_holder);

DROP PROCEDURE IF EXISTS sp_transfer;
DELIMITER $$
CREATE PROCEDURE sp_transfer(
    IN p_from BIGINT,
    IN p_to BIGINT,
    IN p_amount BIGINT,
    OUT p_status VARCHAR(100)
)
BEGIN
    DECLARE v_rows INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_status = 'FAILED - transaction rolled back';
    END;

    START TRANSACTION;
    IF p_amount <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Amount must be positive';
    END IF;

    UPDATE accounts
       SET balance = balance - p_amount
     WHERE account_id = p_from AND balance >= p_amount;
    SET v_rows = ROW_COUNT();
    IF v_rows <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient funds or source account missing';
    END IF;

    UPDATE accounts SET balance = balance + p_amount WHERE account_id = p_to;
    IF ROW_COUNT() <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Destination account missing';
    END IF;

    COMMIT;
    SET p_status = 'SUCCESS';
END$$
DELIMITER ;

-- Verify balances before and after a successful/failed call.
SELECT * FROM accounts ORDER BY account_id;
