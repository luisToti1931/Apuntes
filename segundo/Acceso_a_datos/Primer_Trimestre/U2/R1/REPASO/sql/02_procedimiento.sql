USE poblado;
DROP PROCEDURE IF EXISTS recaudacion_taller;

-- Chuletario: Plantillas de métodos DAO > G · Procedimiento almacenado con parámetro OUT
-- Suma de los importes de las inscripciones de un taller. 0.00 si no tiene ninguna.
DELIMITER //
CREATE PROCEDURE recaudacion_taller(IN p_taller_id INT, OUT p_total DECIMAL(10,2))
BEGIN
    SELECT COALESCE(SUM(importe), 0) INTO p_total
    FROM inscripciones
    WHERE taller_id = p_taller_id;
END //
DELIMITER ;
