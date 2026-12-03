USE ad_ud2;

CREATE TABLE IF NOT EXISTS fichaje (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    jugador_id INT NOT NULL UNIQUE,
    club_id INT NOT NULL,
    coste DECIMAL(10,2) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_fichaje_coste CHECK (coste > 0),
    CONSTRAINT fk_fichaje_jugador FOREIGN KEY (jugador_id) REFERENCES jugador(id),
    CONSTRAINT fk_fichaje_club FOREIGN KEY (club_id) REFERENCES club(id)
);

DROP PROCEDURE IF EXISTS contar_clubes_ciudad;
DELIMITER //
CREATE PROCEDURE contar_clubes_ciudad(
    IN p_ciudad VARCHAR(90), OUT p_total INT)
BEGIN
    SELECT COUNT(*) INTO p_total FROM club WHERE ciudad = p_ciudad;
END //
DELIMITER ;